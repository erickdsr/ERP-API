package com.example.system_erp.stock.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class StockForProductNotFoundException extends ResponseStatusException {

    public StockForProductNotFoundException(Long productId) {
        super(HttpStatus.NOT_FOUND, "Stock not found for product id: " + productId);
    }
}
