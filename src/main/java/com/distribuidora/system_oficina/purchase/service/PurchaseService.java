package com.distribuidora.system_oficina.purchase.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.distribuidora.system_oficina.employee.entity.Employee;
import com.distribuidora.system_oficina.employee.repository.EmployeeRepository;
import com.distribuidora.system_oficina.product.entity.Product;
import com.distribuidora.system_oficina.product.repository.ProductRepository;
import com.distribuidora.system_oficina.purchase.dto.PurchaseItemDTO;
import com.distribuidora.system_oficina.purchase.dto.PurchaseDeletionResponse;
import com.distribuidora.system_oficina.purchase.dto.PurchaseRequestDTO;
import com.distribuidora.system_oficina.purchase.dto.PurchaseResponseDTO;
import com.distribuidora.system_oficina.purchase.entity.Purchase;
import com.distribuidora.system_oficina.purchase.entity.PurchaseItem;
import com.distribuidora.system_oficina.purchase.enums.PurchaseDeletionAction;
import com.distribuidora.system_oficina.purchase.enums.Status;
import com.distribuidora.system_oficina.purchase.exception.PurchaseNotFoundException;
import com.distribuidora.system_oficina.purchase.exception.PurchaseRelatedEntityNotFoundException;
import com.distribuidora.system_oficina.purchase.mapper.PurchaseMapper;
import com.distribuidora.system_oficina.purchase.repository.PurchaseItemRepository;
import com.distribuidora.system_oficina.purchase.repository.PurchaseRepository;
import com.distribuidora.system_oficina.purchase.validator.PurchaseValidator;
import com.distribuidora.system_oficina.stock.entity.StockMovementType;
import com.distribuidora.system_oficina.stock.repository.StockMovementRepository;
import com.distribuidora.system_oficina.stock.service.StockService;
import com.distribuidora.system_oficina.supplier.entity.Supplier;
import com.distribuidora.system_oficina.supplier.repository.SupplierRepository;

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
    public PurchaseResponseDTO create(PurchaseRequestDTO dto) {
        Supplier supplier = findSupplier(dto.supplierId());
        Employee employee = findEmployee(dto.employeeId());
        Purchase purchase = purchaseMapper.toEntity(dto, supplier, employee);
        BigDecimal totalGeral = BigDecimal.ZERO;

        for (PurchaseItemDTO itemDto : dto.items()) {
            Product product = findProduct(itemDto.productId());
            PurchaseItem purchaseItem = purchaseMapper.toItemEntity(itemDto, product, purchase);
            purchase.getItems().add(purchaseItem);
            totalGeral = totalGeral.add(purchaseItem.getSubtotal());
        }

        purchase.setTotal(totalGeral);
        return purchaseMapper.toResponse(purchaseRepository.save(purchase));
    }

    @Transactional(readOnly = true)
    public List<PurchaseResponseDTO> list(boolean includeInactive) {
        return (includeInactive ? purchaseRepository.findAll() : purchaseRepository.findActivePurchases()).stream()
                .map(purchaseMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PurchaseResponseDTO findById(Integer id) {
        return purchaseMapper.toResponse(findPurchase(id));
    }

    @Transactional
    public PurchaseResponseDTO confirm(Integer id) {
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
    public PurchaseResponseDTO cancel(Integer id) {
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
