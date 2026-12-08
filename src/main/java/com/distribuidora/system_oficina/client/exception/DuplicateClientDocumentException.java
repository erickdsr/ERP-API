package com.distribuidora.system_oficina.client.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class DuplicateClientDocumentException extends ResponseStatusException {

    public DuplicateClientDocumentException(String document) {
        super(HttpStatus.CONFLICT, "CPF/CNPJ already registered: " + document);
    }
}
