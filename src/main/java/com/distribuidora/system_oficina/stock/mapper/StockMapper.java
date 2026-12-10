package com.distribuidora.system_oficina.stock.mapper;

import com.distribuidora.system_oficina.employee.entity.Employee;
import com.distribuidora.system_oficina.product.entity.Product;
import com.distribuidora.system_oficina.stock.dto.StockRequest;
import com.distribuidora.system_oficina.stock.dto.StockResponse;
import com.distribuidora.system_oficina.stock.entity.Stock;
import com.distribuidora.system_oficina.stock.entity.StockMovement;
import com.distribuidora.system_oficina.stock.enums.StockMovementType;
import org.springframework.stereotype.Component;

@Component
public class StockMapper {

    public Stock toEntity(StockRequest dto, Product product) {
        return new Stock(
                null,
                product,
                dto.quantity(),
                dto.minQuantity() == null ? 5 : dto.minQuantity(),
                trimToNull(dto.location()),
                null);
    }

    public Stock updatedEntity(Stock existing, StockRequest dto, Product product) {
        existing.setProduct(product);
        existing.setQuantity(dto.quantity());
        existing.setMinQuantity(dto.minQuantity() == null ? 5 : dto.minQuantity());
        existing.setLocation(trimToNull(dto.location()));
        return existing;
    }

    public StockResponse toResponse(Stock stock) {
        return StockResponse.builder()
                .id(stock.getId())
                .productId(stock.getProduct() == null ? null : stock.getProduct().getId())
                .quantity(stock.getQuantity())
                .minQuantity(stock.getMinQuantity())
                .location(stock.getLocation())
                .updatedAt(stock.getUpdatedAt())
                .build();
    }

    public StockMovement toMovementEntity(
            Product product,
            Employee employee,
            StockMovementType type,
            Integer quantity,
            String reason,
            Integer previousBalance,
            Integer currentBalance) {
        return new StockMovement(null, product, employee, type, trimToNull(reason), quantity, previousBalance, currentBalance, null);
    }

    public com.distribuidora.system_oficina.stock.dto.StockMovement toMovementResponse(StockMovement movement) {
        return com.distribuidora.system_oficina.stock.dto.StockMovement.builder()
                .id(movement.getId())
                .product(movement.getProduct() == null ? null : movement.getProduct().getId())
                .employee(movement.getEmployee() == null ? null : movement.getEmployee().getId())
                .type(movement.getType())
                .reason(movement.getReason())
                .quantity(movement.getQuantity())
                .previousBalance(movement.getPreviousBalance())
                .currentBalance(movement.getCurrentBalance())
                .createdAt(movement.getCreatedAt())
                .build();
    }

    private String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
