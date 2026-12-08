package com.distribuidora.system_oficina.employee.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class EmployeeRoleNotFoundException extends ResponseStatusException {

    public EmployeeRoleNotFoundException(String roleName) {
        super(HttpStatus.NOT_FOUND, "Role not found with name: " + roleName);
    }
}
