package com.distribuidora.system_oficina.employee.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class EmployeeBusinessRuleException extends ResponseStatusException {

    public EmployeeBusinessRuleException(String message) {
        super(HttpStatus.BAD_REQUEST, message);
    }
}
