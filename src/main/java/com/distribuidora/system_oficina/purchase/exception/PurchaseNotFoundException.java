package com.distribuidora.system_oficina.purchase.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class PurchaseNotFoundException extends ResponseStatusException {

    public PurchaseNotFoundException(Integer id) {
        super(HttpStatus.NOT_FOUND, "Purchase not found with id: " + id);
    }
}
