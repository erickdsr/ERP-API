package com.example.system_erp.purchase.service;

import java.util.Comparator;
import java.math.BigDecimal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.system_erp.employee.entity.Employee;
import com.example.system_erp.employee.repository.EmployeeRepository;
import com.example.system_erp.product.entity.Product;
import com.example.system_erp.product.repository.ProductRepository;
import com.example.system_erp.purchase.dto.PurchaseDeletionResponse;
import com.example.system_erp.purchase.dto.PurchaseRequest;
import com.example.system_erp.purchase.dto.PurchaseResponse;
import com.example.system_erp.purchase.entity.Purchase;
import com.example.system_erp.purchase.entity.PurchaseItem;
import com.example.system_erp.purchase.enums.PurchaseDeletionAction;
import com.example.system_erp.purchase.enums.Status;
import com.example.system_erp.purchase.exception.PurchaseBusinessRuleException;
import com.example.system_erp.purchase.exception.PurchaseNotFoundException;
import com.example.system_erp.purchase.exception.PurchaseRelatedEntityNotFoundException;
import com.example.system_erp.purchase.mapper.PurchaseMapper;
import com.example.system_erp.purchase.repository.PurchaseItemRepository;
import com.example.system_erp.purchase.repository.PurchaseRepository;
import com.example.system_erp.purchase.validator.PurchaseValidator;
import com.example.system_erp.stock.enums.StockMovementType;
import com.example.system_erp.stock.repository.StockMovementRepository;
import com.example.system_erp.stock.service.StockService;
import com.example.system_erp.supplier.entity.Supplier;
import com.example.system_erp.supplier.repository.SupplierRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PurchaseService {

    private final PurchaseRepository purchaseRepository;
    private final SupplierRepository supplierRepository;
    private final EmployeeRepository employeeRepository;
    private final ProductRepository productRepository;
    private final PurchaseItemRepository purchaseItemRepository;
    private final StockMovementRepository stockMovementRepository;
    private final StockService stockService;
    private final PurchaseMapper purchaseMapper;
    private final PurchaseValidator purchaseValidator;

    @Transactional
    public PurchaseResponse create(PurchaseRequest dto, Integer actorId) {
        Supplier supplier = findSupplier(dto.supplierId());
        Employee employee = findEmployee(actorId);
        Purchase purchase = purchaseMapper.toEntity(dto, supplier, employee);
        BigDecimal total = BigDecimal.ZERO;

        for (com.example.system_erp.purchase.dto.PurchaseItem itemDto : dto.items()) {
            Product product = findProduct(itemDto.productId());
            PurchaseItem purchaseItem = purchaseMapper.toItemEntity(itemDto, product, purchase);
            purchase.getItems().add(purchaseItem);
            total = total.add(purchaseItem.getSubtotal());
        }

        purchase.setTotal(total);
        return purchaseMapper.toResponse(purchaseRepository.save(purchase));
    }

    @Transactional(readOnly = true)
    public Page<PurchaseResponse> list(boolean includeInactive, Pageable pageable) {
        return (includeInactive ? purchaseRepository.findAll(pageable) : purchaseRepository.findActive(pageable))
                .map(purchaseMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public PurchaseResponse findById(Integer id) {
        return purchaseMapper.toResponse(findPurchase(id));
    }

    @Transactional
    public PurchaseResponse confirm(Integer id, Integer actorId) {
        Purchase purchase = purchaseRepository.findLockedById(id)
                .orElseThrow(() -> new PurchaseNotFoundException(id));
        purchaseValidator.validateCanConfirm(purchase);
        supplierRepository.findLockedByIdAndStatusTrue(purchase.getSupplier().getId())
                .orElseThrow(() -> new PurchaseBusinessRuleException("Inactive supplier"));

        var items = purchase.getItems().stream()
                .sorted(Comparator.comparing(i -> i.getProduct().getId())).toList();
        var productIds = items.stream().map(i -> i.getProduct().getId()).distinct().toList();
        if (!productIds.isEmpty()
                && productRepository.findByIdInAndActiveTrueOrderByIdAsc(productIds).size() != productIds.size()) {
            throw new PurchaseBusinessRuleException("Inactive product");
        }

        for (PurchaseItem item : items) {
            stockService.registerMovement(item.getProduct(), employeeRepository.getReferenceById(actorId),
                    StockMovementType.ENTRADA, item.getQuantity(), "Compra #" + purchase.getId() + " recebida", purchase);
        }
        purchase.setStatus(Status.RECEBIDA);
        return purchaseMapper.toResponse(purchaseRepository.save(purchase));
    }

    @Transactional
    public PurchaseResponse cancel(Integer id) {
        Purchase purchase = purchaseRepository.findLockedById(id)
                .orElseThrow(() -> new PurchaseNotFoundException(id));
        purchaseValidator.validateCanCancel(purchase);

        purchase.setStatus(Status.CANCELADA);
        return purchaseMapper.toResponse(purchaseRepository.save(purchase));
    }

    @Transactional
    public PurchaseDeletionResponse delete(Integer id) {
        Purchase purchase = purchaseRepository.findLockedById(id)
                .orElseThrow(() -> new PurchaseNotFoundException(id));

        long purchaseItems = purchase.getItems() == null ? purchaseItemRepository.countByPurchaseId(id) : purchase.getItems().size();
        long stockMovements = stockMovementRepository.countByPurchaseId(id);
        var dependencies = java.util.Map.of(
                "purchaseItems", purchaseItems,
                "stockMovements", stockMovements);

        if (purchase.getStatus() == Status.PENDENTE && stockMovements == 0) {
            purchaseRepository.delete(purchase);
            purchaseRepository.flush();
            return new PurchaseDeletionResponse(
                    true,
                    PurchaseDeletionAction.DELETED,
                    "Compra excluida com sucesso.",
                    dependencies);
        }

        purchase.deactivate();
        purchaseRepository.save(purchase);
        return new PurchaseDeletionResponse(
                true,
                PurchaseDeletionAction.DEACTIVATED,
                "A compra possui historico e foi desativada.",
                dependencies);
    }

    private Purchase findPurchase(Integer id) {
        return purchaseRepository.findById(id).orElseThrow(() -> new PurchaseNotFoundException(id));
    }

    private Supplier findSupplier(Integer id) {
        return supplierRepository.findById(id)
                .filter(record -> Boolean.TRUE.equals(record.getStatus()))
                .orElseThrow(() -> new PurchaseRelatedEntityNotFoundException("Supplier", id));
    }

    private Employee findEmployee(Integer id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new PurchaseRelatedEntityNotFoundException("Employee", id));
    }

    private Product findProduct(Long id) {
        return productRepository.findById(id)
                .filter(Product::isActive)
                .orElseThrow(() -> new PurchaseRelatedEntityNotFoundException("Product", id));
    }
}
