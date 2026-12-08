package com.distribuidora.system_oficina.client.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class ClientNotFoundException extends ResponseStatusException {

    public ClientNotFoundException(Integer id) {
        super(HttpStatus.NOT_FOUND, "Client not found with id: " + id);
    }
}
