package com.example.system_erp.product.service;

import com.example.system_erp.security.FinancialAccess;
import org.springframework.security.access.AccessDeniedException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.system_erp.category.entity.Category;
import com.example.system_erp.category.repository.CategoryRepository;
import com.example.system_erp.deletion.DeletionReport;
import com.example.system_erp.deletion.DeletionService;
import com.example.system_erp.product.dto.ProductRequest;
import com.example.system_erp.product.dto.ProductResponse;
import com.example.system_erp.product.entity.Product;
import com.example.system_erp.product.exception.ProductBusinessRuleException;
import com.example.system_erp.product.exception.ProductNotFoundException;
import com.example.system_erp.product.exception.ProductRelatedEntityNotFoundException;
import com.example.system_erp.product.mapper.ProductMapper;
import com.example.system_erp.product.repository.ProductRepository;
import com.example.system_erp.product.validator.ProductValidator;
import com.example.system_erp.supplier.entity.Supplier;
import com.example.system_erp.supplier.repository.SupplierRepository;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;
    private final ProductMapper productMapper;
    private final ProductValidator productValidator;
    private final DeletionService deletionService;

    @Transactional(readOnly = true)
    public Page<ProductResponse> findAll(boolean includeInactive, Pageable pageable) {
        if (!FinancialAccess.canReadCosts()
                && pageable.getSort().getOrderFor("costPrice") != null) {
            throw new AccessDeniedException("Cost sorting is restricted");
        }
        Pageable pageRequest = pageable.getSort().isSorted()
                ? pageable
                : PageRequest.of(
                        pageable.getPageNumber(),
                        pageable.getPageSize(),
                        Sort.by("id").ascending());
        Page<Product> products = includeInactive
                ? productRepository.findAll(pageRequest)
                : productRepository.findAllByActive(true, pageRequest);
        return products.map(productMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public ProductResponse findById(Long id) {
        return productRepository.findById(id)
                .map(productMapper::toResponse)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    @Transactional
    public ProductResponse create(ProductRequest dto) {
        requireCostPermission();
        if (dto.costPrice() == null) {
            throw new ProductBusinessRuleException("O preco de custo e obrigatorio no cadastro");
        }
        Category category = findCategory(dto.categoryId());
        Supplier supplier = findSupplier(dto.supplierId());
        productValidator.validate(dto, null);

        Product product = productMapper.toEntity(dto, category, supplier);
        return productMapper.toResponse(productRepository.save(product));
    }

    @Transactional
    public ProductResponse update(Long id, ProductRequest dto) {
        if (dto.costPrice() != null) {
            requireCostPermission();
        }
        Product existingProduct = productRepository.findLockedById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        Category category = findCategory(dto.categoryId());
        Supplier supplier = findSupplier(dto.supplierId());
        if (dto.costPrice() == null) {
            dto = dto.toBuilder().costPrice(existingProduct.getCostPrice()).build();
        }
        productValidator.validate(dto, existingProduct.getId());

        Product updatedProduct = productMapper.updatedEntity(existingProduct, dto, category, supplier);
        return productMapper.toResponse(productRepository.save(updatedProduct));
    }

    @Transactional
    public void delete(Long id) {
        deletionService.deleteProduct(id);
    }

    @Transactional(readOnly = true)
    public DeletionReport getDeletionReport(Long id) {
        return deletionService.reportProduct(id);
    }

    private void requireCostPermission() {
        if (!FinancialAccess.canReadCosts()) {
            throw new AccessDeniedException("Only managers can set product costs");
        }
    }

    private Category findCategory(Integer id) {
        return categoryRepository.findById(id)
                .filter(category -> Boolean.TRUE.equals(category.getStatus()))
                .orElseThrow(() -> new ProductRelatedEntityNotFoundException("Category", id));
    }

    private Supplier findSupplier(Integer id) {
        return supplierRepository.findById(id)
                .filter(supplier -> Boolean.TRUE.equals(supplier.getStatus()))
                .orElseThrow(() -> new ProductRelatedEntityNotFoundException("Supplier", id));
    }
}
