package com.distribuidora.system_oficina.purchase.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class PurchaseRelatedEntityNotFoundException extends ResponseStatusException {

    public PurchaseRelatedEntityNotFoundException(String entity, Object id) {
        super(HttpStatus.NOT_FOUND, entity + " not found with id: " + id);
    }
}
