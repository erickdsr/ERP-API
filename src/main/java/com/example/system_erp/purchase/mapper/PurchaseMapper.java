package com.example.system_erp.purchase.mapper;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

import com.example.system_erp.employee.entity.Employee;
import com.example.system_erp.product.entity.Product;
import com.example.system_erp.purchase.dto.PurchaseRequest;
import com.example.system_erp.purchase.dto.PurchaseResponse;
import com.example.system_erp.purchase.entity.Purchase;
import com.example.system_erp.purchase.entity.PurchaseItem;
import com.example.system_erp.purchase.enums.Status;
import com.example.system_erp.supplier.entity.Supplier;

import com.example.system_erp.security.FinancialAccess;

@Component
public class PurchaseMapper {

    public Purchase toEntity(PurchaseRequest dto, Supplier supplier, Employee employee) {
        return new Purchase(
                null,
                supplier,
                employee,
                BigDecimal.ZERO,
                Status.PENDENTE,
                true,
                trimToNull(dto.notes()),
                null,
                null,
                new ArrayList<>());
    }

    public PurchaseItem toItemEntity(
            com.example.system_erp.purchase.dto.PurchaseItem dto,
            Product product,
            Purchase purchase) {
        BigDecimal subtotal = BigDecimal.valueOf(dto.quantity()).multiply(dto.unitCost());
        return new PurchaseItem(null, purchase, product, dto.quantity(), dto.unitCost(), subtotal);
    }

    public PurchaseResponse toResponse(Purchase purchase) {
        List<com.example.system_erp.purchase.dto.PurchaseItem> items = purchase.getItems() == null
                ? List.of()
                : purchase.getItems().stream().map(this::toItemResponse).toList();

        return PurchaseResponse.builder()
                .id(purchase.getId())
                .supplierId(purchase.getSupplier() == null ? null : purchase.getSupplier().getId())
                .supplierName(purchase.getSupplier() == null ? null : purchase.getSupplier().getName())
                .employeeId(purchase.getEmployee() == null ? null : purchase.getEmployee().getId())
                .employeeName(purchase.getEmployee() == null ? null : purchase.getEmployee().getName())
                .total(FinancialAccess.canReadCosts() ? purchase.getTotal() : null)
                .status(purchase.getStatus())
                .active(purchase.getActive() == null || purchase.getActive())
                .notes(purchase.getNotes())
                .createdAt(purchase.getCreatedAt())
                .updatedAt(purchase.getUpdatedAt())
                .items(items)
                .build();
    }

    private com.example.system_erp.purchase.dto.PurchaseItem toItemResponse(PurchaseItem item) {
        return com.example.system_erp.purchase.dto.PurchaseItem.builder()
                .productId(item.getProduct() == null ? null : item.getProduct().getId())
                .quantity(item.getQuantity())
                .unitCost(FinancialAccess.canReadCosts() ? item.getUnitCost() : null)
                .subtotal(FinancialAccess.canReadCosts() ? item.getSubtotal() : null)
                .build();
    }

    private String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
