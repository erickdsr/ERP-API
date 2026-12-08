package com.distribuidora.system_oficina.product.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class ProductBusinessRuleException extends ResponseStatusException {

    public ProductBusinessRuleException(String message) {
        super(HttpStatus.BAD_REQUEST, message);
    }
}
