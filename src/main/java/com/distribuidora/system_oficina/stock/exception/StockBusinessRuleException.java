package com.distribuidora.system_oficina.stock.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class StockBusinessRuleException extends ResponseStatusException {

    public StockBusinessRuleException(String message) {
        super(HttpStatus.BAD_REQUEST, message);
    }
}
