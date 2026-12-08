package com.distribuidora.system_oficina.sale.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class SaleRelatedEntityNotFoundException extends ResponseStatusException {
    public SaleRelatedEntityNotFoundException(String entity, Object id) {
        super(HttpStatus.NOT_FOUND, entity + " não encontrado com id: " + id);
    }
}
