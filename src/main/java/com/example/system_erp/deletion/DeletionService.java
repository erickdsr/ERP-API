package com.example.system_erp.deletion;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.system_erp.category.entity.Category;
import com.example.system_erp.category.repository.CategoryRepository;
import com.example.system_erp.client.entity.Client;
import com.example.system_erp.client.repository.ClientRepository;
import com.example.system_erp.deletion.enums.DeletionMode;
import com.example.system_erp.deletion.enums.DeletionResource;
import com.example.system_erp.deletion.exception.DeletionResourceNotFoundException;
import com.example.system_erp.deletion.mapper.DeletionMapper;
import com.example.system_erp.deletion.validator.DeletionValidator;
import com.example.system_erp.employee.entity.Employee;
import com.example.system_erp.employee.repository.EmployeeRepository;
import com.example.system_erp.product.entity.Product;
import com.example.system_erp.product.repository.ProductRepository;
import com.example.system_erp.purchase.entity.Purchase;
import com.example.system_erp.purchase.repository.PurchaseItemRepository;
import com.example.system_erp.purchase.repository.PurchaseRepository;
import com.example.system_erp.sale.entity.Sale;
import com.example.system_erp.sale.repository.SaleItemRepository;
import com.example.system_erp.sale.repository.SalePaymentsRepository;
import com.example.system_erp.sale.repository.SaleRepository;
import com.example.system_erp.stock.repository.StockMovementRepository;
import com.example.system_erp.stock.repository.StockRepository;
import com.example.system_erp.supplier.entity.Supplier;
import com.example.system_erp.supplier.repository.SupplierRepository;

@Service
@RequiredArgsConstructor
public class DeletionService {

    private final CategoryRepository categoryRepository;
    private final ClientRepository clientRepository;
    private final EmployeeRepository employeeRepository;
    private final ProductRepository productRepository;
    private final PurchaseRepository purchaseRepository;
    private final PurchaseItemRepository purchaseItemRepository;
    private final SaleRepository saleRepository;
    private final SaleItemRepository saleItemRepository;
    private final SalePaymentsRepository salePaymentsRepository;
    private final StockRepository stockRepository;
    private final StockMovementRepository stockMovementRepository;
    private final SupplierRepository supplierRepository;
    private final DeletionMapper deletionMapper;
    private final DeletionValidator deletionValidator;

    @Transactional(readOnly = true)
    public DeletionReport report(DeletionResource resource, Integer id) {
        if (resource == DeletionResource.PRODUCT) {
            return reportProduct(id.longValue());
        }
        assertExists(resource, id);
        Map<String, Long> dependencies = dependenciesFor(resource, id);
        return deletionMapper.toReport(resource, id.longValue(), dependencies);
    }

    @Transactional(readOnly = true)
    public DeletionReport reportProduct(Long id) {
        findProduct(id);
        Map<String, Long> dependencies = new LinkedHashMap<>();
        addProductTreeCounts(dependencies, List.of(id));
        return deletionMapper.toReport(DeletionResource.PRODUCT, id, dependencies);
    }

    @Transactional
    public DeletionResult delete(DeletionResource resource, Integer id) {
        if (resource == DeletionResource.PRODUCT) {
            return deleteProduct(id.longValue());
        }
        DeletionReport report = report(resource, id);
        if (!deletionValidator.allowsPhysicalDeletion(report.dependencies())) {
            softDelete(resource, id);
            return deletionMapper.toResult(resource, id.longValue(), DeletionMode.SOFT_DELETE, report);
        }

        deleteRoot(resource, id);
        return deletionMapper.toResult(resource, id.longValue(), DeletionMode.PHYSICAL_DELETE, report);
    }

    @Transactional
    public DeletionResult deleteProduct(Long id) {
        DeletionReport report = reportProduct(id);
        if (!deletionValidator.allowsPhysicalDeletion(report.dependencies())) {
            Product product = findProduct(id);
            product.deactivate();
            productRepository.save(product);
            return deletionMapper.toResult(DeletionResource.PRODUCT, id, DeletionMode.SOFT_DELETE, report);
        }

        productRepository.delete(findProduct(id));
        return deletionMapper.toResult(DeletionResource.PRODUCT, id, DeletionMode.PHYSICAL_DELETE, report);
    }

    private Map<String, Long> dependenciesFor(DeletionResource resource, Integer id) {
        return switch (resource) {
            case CATEGORY -> categoryDependencies(id);
            case CLIENT -> clientDependencies(id);
            case EMPLOYEE -> employeeDependencies(id);
            case PRODUCT -> productDependencies(id);
            case SUPPLIER -> supplierDependencies(id);
        };
    }

    private Map<String, Long> categoryDependencies(Integer id) {
        List<Long> productIds = productRepository.findAllByCategoryId(id).stream()
                .map(Product::getId)
                .toList();
        Map<String, Long> dependencies = new LinkedHashMap<>();
        dependencies.put("products", (long) productIds.size());
        addProductTreeCounts(dependencies, productIds);
        return dependencies;
    }

    private Map<String, Long> clientDependencies(Integer id) {
        List<Integer> saleIds = saleRepository.findByClientId(id).stream().map(Sale::getId).toList();
        Map<String, Long> dependencies = new LinkedHashMap<>();
        dependencies.put("sales", (long) saleIds.size());
        dependencies.put("saleItems", saleIds.isEmpty() ? 0 : saleItemRepository.countBySaleIdIn(saleIds));
        dependencies.put("salePayments", saleIds.isEmpty() ? 0 : salePaymentsRepository.countBySaleIdIn(saleIds));
        return dependencies;
    }

    private Map<String, Long> employeeDependencies(Integer id) {
        Map<String, Long> dependencies = new LinkedHashMap<>();
        dependencies.put("purchases", purchaseRepository.countByEmployeeId(id));
        dependencies.put("sales", saleRepository.countByEmployeeId(id));
        dependencies.put("movements", stockMovementRepository.countByEmployeeId(id));
        return dependencies;
    }

    private Map<String, Long> productDependencies(Integer id) {
        Map<String, Long> dependencies = new LinkedHashMap<>();
        addProductTreeCounts(dependencies, List.of(id.longValue()));
        return dependencies;
    }

    private Map<String, Long> supplierDependencies(Integer id) {
        List<Long> productIds = productRepository.findAllBySupplierId(id).stream()
                .map(Product::getId)
                .toList();
        List<Integer> purchaseIds = purchaseRepository.findBySupplierId(id).stream().map(Purchase::getId).toList();
        Map<String, Long> dependencies = new LinkedHashMap<>();
        dependencies.put("products", (long) productIds.size());
        dependencies.put("purchases", (long) purchaseIds.size());
        dependencies.put("purchaseItems", purchaseIds.isEmpty() ? 0 : purchaseItemRepository.countByPurchaseIdIn(purchaseIds));
        addProductTreeCounts(dependencies, productIds);
        return dependencies;
    }

    private void addProductTreeCounts(Map<String, Long> dependencies, Collection<Long> productIds) {
        dependencies.putIfAbsent("stock", 0L);
        dependencies.putIfAbsent("movements", 0L);
        dependencies.putIfAbsent("purchaseItems", 0L);
        dependencies.putIfAbsent("sales", 0L);
        dependencies.putIfAbsent("saleItems", 0L);

        if (productIds.isEmpty()) {
            return;
        }

        List<Integer> saleIds = saleItemRepository.findSaleIdsByProductIdIn(productIds).stream().toList();
        dependencies.compute("stock", (key, value) -> value + stockRepository.countByProductIdIn(productIds));
        dependencies.compute("movements", (key, value) -> value + stockMovementRepository.countByProductIdIn(productIds));
        dependencies.compute("purchaseItems", (key, value) -> value + purchaseItemRepository.countByProductIdIn(productIds));
        dependencies.compute("sales", (key, value) -> value + saleIds.size());
        dependencies.compute("saleItems", (key, value) -> value + saleItemRepository.countByProductIdIn(productIds));
    }

    private void softDelete(DeletionResource resource, Integer id) {
        switch (resource) {
            case CATEGORY -> {
                Category category = findCategory(id);
                category.setStatus(false);
                categoryRepository.save(category);
            }
            case CLIENT -> {
                Client client = findClient(id);
                client.setStatus(false);
                clientRepository.save(client);
            }
            case EMPLOYEE -> {
                Employee employee = findEmployee(id);
                employee.setStatus(false);
                employeeRepository.save(employee);
            }
            case PRODUCT -> {
                Product product = findProduct(id);
                product.deactivate();
                productRepository.save(product);
            }
            case SUPPLIER -> {
                Supplier supplier = findSupplier(id);
                supplier.setStatus(false);
                supplierRepository.save(supplier);
            }
        }
    }

    private void deleteRoot(DeletionResource resource, Integer id) {
        switch (resource) {
            case CATEGORY -> categoryRepository.delete(findCategory(id));
            case CLIENT -> clientRepository.delete(findClient(id));
            case EMPLOYEE -> employeeRepository.delete(findEmployee(id));
            case PRODUCT -> productRepository.delete(findProduct(id));
            case SUPPLIER -> supplierRepository.delete(findSupplier(id));
        }
    }

    private void assertExists(DeletionResource resource, Integer id) {
        switch (resource) {
            case CATEGORY -> findCategory(id);
            case CLIENT -> findClient(id);
            case EMPLOYEE -> findEmployee(id);
            case PRODUCT -> findProduct(id);
            case SUPPLIER -> findSupplier(id);
        }
    }

    private Category findCategory(Integer id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new DeletionResourceNotFoundException("Categoria", id));
    }

    private Client findClient(Integer id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new DeletionResourceNotFoundException("Cliente", id));
    }

    private Employee findEmployee(Integer id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new DeletionResourceNotFoundException("Funcionário", id));
    }

    private Product findProduct(Integer id) {
        return productRepository.findById(id.longValue())
                .orElseThrow(() -> new DeletionResourceNotFoundException("Produto", id));
    }

    private Product findProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new DeletionResourceNotFoundException("Produto", id));
    }

    private Supplier findSupplier(Integer id) {
        return supplierRepository.findById(id)
                .orElseThrow(() -> new DeletionResourceNotFoundException("Fornecedor", id));
    }
}
