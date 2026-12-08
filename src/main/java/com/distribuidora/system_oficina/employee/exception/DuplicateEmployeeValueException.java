package com.distribuidora.system_oficina.employee.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class DuplicateEmployeeValueException extends ResponseStatusException {

    public DuplicateEmployeeValueException(String message) {
        super(HttpStatus.CONFLICT, message);
    }
}
