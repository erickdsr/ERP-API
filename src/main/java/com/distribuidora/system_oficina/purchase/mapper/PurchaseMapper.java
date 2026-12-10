package com.distribuidora.system_oficina.purchase.mapper;

import com.distribuidora.system_oficina.employee.entity.Employee;
import com.distribuidora.system_oficina.product.entity.Product;
import com.distribuidora.system_oficina.purchase.dto.PurchaseRequest;
import com.distribuidora.system_oficina.purchase.dto.PurchaseResponse;
import com.distribuidora.system_oficina.purchase.entity.Purchase;
import com.distribuidora.system_oficina.purchase.entity.PurchaseItem;
import com.distribuidora.system_oficina.purchase.enums.Status;
import com.distribuidora.system_oficina.supplier.entity.Supplier;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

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
            com.distribuidora.system_oficina.purchase.dto.PurchaseItem dto,
            Product product,
            Purchase purchase) {
        BigDecimal subtotal = BigDecimal.valueOf(dto.quantity()).multiply(dto.unitCost());
        return new PurchaseItem(null, purchase, product, dto.quantity(), dto.unitCost(), subtotal);
    }

    public PurchaseResponse toResponse(Purchase purchase) {
        List<com.distribuidora.system_oficina.purchase.dto.PurchaseItem> items = purchase.getItems() == null
                ? List.of()
                : purchase.getItems().stream().map(this::toItemResponse).toList();

        return PurchaseResponse.builder()
                .id(purchase.getId())
                .supplierId(purchase.getSupplier() == null ? null : purchase.getSupplier().getId())
                .supplierName(purchase.getSupplier() == null ? null : purchase.getSupplier().getName())
                .employeeId(purchase.getEmployee() == null ? null : purchase.getEmployee().getId())
                .employeeName(purchase.getEmployee() == null ? null : purchase.getEmployee().getName())
                .total(purchase.getTotal())
                .status(purchase.getStatus())
                .active(purchase.getActive() == null || purchase.getActive())
                .notes(purchase.getNotes())
                .createdAt(purchase.getCreatedAt())
                .updatedAt(purchase.getUpdatedAt())
                .items(items)
                .build();
    }

    private com.distribuidora.system_oficina.purchase.dto.PurchaseItem toItemResponse(PurchaseItem item) {
        return com.distribuidora.system_oficina.purchase.dto.PurchaseItem.builder()
                .productId(item.getProduct() == null ? null : item.getProduct().getId())
                .quantity(item.getQuantity())
                .unitCost(item.getUnitCost())
                .subtotal(item.getSubtotal())
                .build();
    }

    private String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
