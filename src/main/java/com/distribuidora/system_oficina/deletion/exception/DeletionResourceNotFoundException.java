package com.distribuidora.system_oficina.deletion.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class DeletionResourceNotFoundException extends ResponseStatusException {
    public DeletionResourceNotFoundException(String resource, Object id) {
        super(HttpStatus.NOT_FOUND, resource + " não encontrado com id: " + id);
    }
}
