package com.example.system_erp.auth.mapper;

import org.springframework.stereotype.Component;

import com.example.system_erp.auth.dto.LoginResponse;
import com.example.system_erp.employee.entity.Employee;
import com.example.system_erp.role.RoleNameNormalizer;

@Component
public class AuthMapper {

    public LoginResponse toLoginResponse(String accessToken, long expiresInMs, Employee employee) {
        return new LoginResponse(
                accessToken,
                "Bearer",
                Math.max(1, (expiresInMs + 999) / 1000),
                employee.getId(),
                RoleNameNormalizer.authority(employee.getRole().getName()),
                employee.getName(),
                employee.isOwner());
    }
}
