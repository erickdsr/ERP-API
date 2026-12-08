package com.distribuidora.system_oficina.stock.validator;

import com.distribuidora.system_oficina.stock.entity.Stock;
import com.distribuidora.system_oficina.stock.enums.StockMovementType;
import com.distribuidora.system_oficina.stock.exception.StockBusinessRuleException;
import org.springframework.stereotype.Component;

@Component
public class StockValidator {

    public void validateMovement(Stock stock, StockMovementType type, Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new StockBusinessRuleException("Movement quantity must be greater than zero");
        }
        if (type == StockMovementType.SAIDA && quantity > stock.getQuantity()) {
            throw new StockBusinessRuleException("Insufficient stock for product id: " + stock.getProduct().getId());
        }
    }
}
