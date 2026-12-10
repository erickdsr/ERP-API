package com.distribuidora.system_oficina.employee.mapper;

import com.distribuidora.system_oficina.employee.dto.EmployeeRequest;
import com.distribuidora.system_oficina.employee.dto.EmployeeResponse;
import com.distribuidora.system_oficina.employee.entity.Employee;
import com.distribuidora.system_oficina.role.entity.Role;
import org.springframework.stereotype.Component;

@Component
public class EmployeeMapper {

    public Employee toEntity(EmployeeRequest dto, Role role, String encodedPassword) {
        Employee employee = new Employee();
        updateEntity(employee, dto, role, encodedPassword);
        return employee;
    }

    public void updateEntity(Employee employee, EmployeeRequest dto, Role role, String encodedPassword) {
        employee.setName(trim(dto.name()));
        employee.setCpf(trim(dto.cpf()));
        employee.setEmail(trim(dto.email()));
        employee.setPhone(trimToNull(dto.phone()));
        employee.setRole(role);
        employee.setStatus(dto.status() == null ? true : dto.status());
        if (encodedPassword != null) {
            employee.setPassword(encodedPassword);
        }
    }

    public EmployeeResponse toResponse(Employee employee) {
        return EmployeeResponse.builder()
                .id(employee.getId())
                .name(employee.getName())
                .cpf(employee.getCpf())
                .email(employee.getEmail())
                .phone(employee.getPhone())
                .roleName(employee.getRole() == null ? null : employee.getRole().getName())
                .status(employee.getStatus())
                .createdAt(employee.getCreatedAt())
                .updatedAt(employee.getUpdatedAt())
                .build();
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }

    private String trimToNull(String value) {
        String trimmed = trim(value);
        return trimmed == null || trimmed.isEmpty() ? null : trimmed;
    }
}
