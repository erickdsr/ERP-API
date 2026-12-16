package com.example.system_erp.stock.validator;

import org.springframework.stereotype.Component;

import com.example.system_erp.stock.entity.Stock;
import com.example.system_erp.stock.enums.StockMovementType;
import com.example.system_erp.stock.exception.StockBusinessRuleException;

@Component
public class StockValidator {

    public void validateMovement(Stock stock, StockMovementType type, Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new StockBusinessRuleException("Movement quantity must be greater than zero");
        }
        if (type == StockMovementType.ENTRADA && quantity > Integer.MAX_VALUE - stock.getQuantity()) {
            throw new StockBusinessRuleException("Stock balance exceeds supported range");
        }
        if (type == StockMovementType.SAIDA && quantity > stock.getQuantity()) {
            throw new StockBusinessRuleException("Insufficient stock for product id: " + stock.getProduct().getId());
        }
    }
}
