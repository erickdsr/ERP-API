package com.distribuidora.system_oficina.product.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class DuplicateProductValueException extends ResponseStatusException {

    public DuplicateProductValueException(String message) {
        super(HttpStatus.CONFLICT, message);
    }
}
