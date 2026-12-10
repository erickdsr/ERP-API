package com.example.system_erp.sale.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class SaleBusinessRuleException extends ResponseStatusException {
    public SaleBusinessRuleException(String message) {
        super(HttpStatus.BAD_REQUEST, message);
    }
}
