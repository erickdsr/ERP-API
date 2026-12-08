package com.distribuidora.system_oficina.stock.mapper;

import com.distribuidora.system_oficina.employee.entity.Employee;
import com.distribuidora.system_oficina.product.entity.Product;
import com.distribuidora.system_oficina.stock.dto.StockMovementDTO;
import com.distribuidora.system_oficina.stock.dto.StockRequestDTO;
import com.distribuidora.system_oficina.stock.dto.StockResponseDTO;
import com.distribuidora.system_oficina.stock.entity.Stock;
import com.distribuidora.system_oficina.stock.entity.StockMovement;
import com.distribuidora.system_oficina.stock.enums.StockMovementType;
import org.springframework.stereotype.Component;

@Component
public class StockMapper {

    public Stock toEntity(StockRequestDTO dto, Product product) {
        return new Stock(
                null,
                product,
                dto.quantity(),
                dto.minQuantity() == null ? 5 : dto.minQuantity(),
                trimToNull(dto.location()),
                null);
    }

    public Stock updatedEntity(Stock existing, StockRequestDTO dto, Product product) {
        existing.setProduct(product);
        existing.setQuantity(dto.quantity());
        existing.setMinQuantity(dto.minQuantity() == null ? 5 : dto.minQuantity());
        existing.setLocation(trimToNull(dto.location()));
        return existing;
    }

    public StockResponseDTO toResponse(Stock stock) {
        return StockResponseDTO.builder()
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

    public StockMovementDTO toMovementResponse(StockMovement movement) {
        return StockMovementDTO.builder()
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
