package com.distribuidora.system_oficina.supplier.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class DuplicateSupplierCnpjException extends ResponseStatusException {

    public DuplicateSupplierCnpjException(String cnpj) {
        super(HttpStatus.CONFLICT, "CNPJ already registered: " + cnpj);
    }
}
