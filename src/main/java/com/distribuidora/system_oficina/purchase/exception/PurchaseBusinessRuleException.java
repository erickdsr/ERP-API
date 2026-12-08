package com.distribuidora.system_oficina.purchase.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class PurchaseBusinessRuleException extends ResponseStatusException {

    public PurchaseBusinessRuleException(String message) {
        super(HttpStatus.BAD_REQUEST, message);
    }
}
