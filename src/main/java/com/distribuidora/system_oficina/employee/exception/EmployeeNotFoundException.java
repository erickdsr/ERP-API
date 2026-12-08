package com.distribuidora.system_oficina.employee.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class EmployeeNotFoundException extends ResponseStatusException {

    public EmployeeNotFoundException(Integer id) {
        super(HttpStatus.NOT_FOUND, "Employee not found with id: " + id);
    }
}
