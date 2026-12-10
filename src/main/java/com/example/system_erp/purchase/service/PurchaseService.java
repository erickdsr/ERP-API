package com.example.system_erp.purchase.service;

import java.math.BigDecimal;
import java.util.List;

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
    public PurchaseResponse create(PurchaseRequest dto) {
        Supplier supplier = findSupplier(dto.supplierId());
        Employee employee = findEmployee(dto.employeeId());
        Purchase purchase = purchaseMapper.toEntity(dto, supplier, employee);
        BigDecimal totalGeral = BigDecimal.ZERO;

        for (com.example.system_erp.purchase.dto.PurchaseItem itemDto : dto.items()) {
            Product product = findProduct(itemDto.productId());
            PurchaseItem purchaseItem = purchaseMapper.toItemEntity(itemDto, product, purchase);
            purchase.getItems().add(purchaseItem);
            totalGeral = totalGeral.add(purchaseItem.getSubtotal());
        }

        purchase.setTotal(totalGeral);
        return purchaseMapper.toResponse(purchaseRepository.save(purchase));
    }

    @Transactional(readOnly = true)
    public List<PurchaseResponse> list(boolean includeInactive) {
        return (includeInactive ? purchaseRepository.findAll() : purchaseRepository.findActive()).stream()
                .map(purchaseMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PurchaseResponse findById(Integer id) {
        return purchaseMapper.toResponse(findPurchase(id));
    }

    @Transactional
    public PurchaseResponse confirm(Integer id) {
        Purchase purchase = findPurchase(id);
        purchaseValidator.validateCanConfirm(purchase);

        purchase.setStatus(Status.RECEBIDA);
        for (PurchaseItem item : purchase.getItems()) {
            stockService.registerMovement(
                    item.getProduct(),
                    purchase.getEmployee(),
                    StockMovementType.ENTRADA,
                    item.getQuantity(),
                    "Compra #" + purchase.getId() + " recebida");
        }
        return purchaseMapper.toResponse(purchaseRepository.save(purchase));
    }

    @Transactional
    public PurchaseResponse cancel(Integer id) {
        Purchase purchase = findPurchase(id);
        purchaseValidator.validateCanCancel(purchase);

        purchase.setStatus(Status.CANCELADA);
        return purchaseMapper.toResponse(purchaseRepository.save(purchase));
    }

    @Transactional
    public PurchaseDeletionResponse delete(Integer id) {
        Purchase purchase = findPurchase(id);

        long purchaseItems = purchase.getItems() == null ? purchaseItemRepository.countByPurchaseId(id) : purchase.getItems().size();
        long stockMovements = stockMovementRepository.countByReasonContaining(receivedMovementReason(id));
        var dependencies = java.util.Map.of(
                "purchaseItems", purchaseItems,
                "stockMovements", stockMovements);

        if (purchase.getStatus() == Status.PENDENTE && stockMovements == 0) {
            purchaseItemRepository.deleteAllByPurchaseIdIn(List.of(id));
            purchaseRepository.delete(purchase);
            purchaseRepository.flush();
            return new PurchaseDeletionResponse(
                    true,
                    PurchaseDeletionAction.DELETED,
                    "Compra excluida com sucesso.",
                    dependencies);
        }

        if (purchase.getStatus() == Status.CANCELADA && stockMovements == 0) {
            purchaseItemRepository.deleteAllByPurchaseIdIn(List.of(id));
            purchaseRepository.delete(purchase);
            purchaseRepository.flush();
            return new PurchaseDeletionResponse(
                    true,
                    PurchaseDeletionAction.DELETED,
                    "Compra cancelada excluida com sucesso.",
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

    private String receivedMovementReason(Integer id) {
        return "Compra #" + id + " recebida";
    }

    private Purchase findPurchase(Integer id) {
        return purchaseRepository.findById(id).orElseThrow(() -> new PurchaseNotFoundException(id));
    }

    private Supplier findSupplier(Integer id) {
        return supplierRepository.findById(id)
                .orElseThrow(() -> new PurchaseRelatedEntityNotFoundException("Supplier", id));
    }

    private Employee findEmployee(Integer id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new PurchaseRelatedEntityNotFoundException("Employee", id));
    }

    private Product findProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new PurchaseRelatedEntityNotFoundException("Product", id));
    }
}
