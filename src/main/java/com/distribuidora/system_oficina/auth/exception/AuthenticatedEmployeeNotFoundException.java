package com.distribuidora.system_oficina.auth.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class AuthenticatedEmployeeNotFoundException extends ResponseStatusException {
    public AuthenticatedEmployeeNotFoundException(String email) {
        super(HttpStatus.NOT_FOUND, "Funcionário autenticado não encontrado: " + email);
    }
}
