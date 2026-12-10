package com.example.system_erp.stock.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class StockBusinessRuleException extends ResponseStatusException {

    public StockBusinessRuleException(String message) {
        super(HttpStatus.BAD_REQUEST, message);
    }
}
