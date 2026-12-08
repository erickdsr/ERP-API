package com.distribuidora.system_oficina.supplier.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class SupplierNotFoundException extends ResponseStatusException {

    public SupplierNotFoundException(Integer id) {
        super(HttpStatus.NOT_FOUND, "Supplier not found with id: " + id);
    }
}
