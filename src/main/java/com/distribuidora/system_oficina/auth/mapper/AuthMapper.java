package com.distribuidora.system_oficina.auth.mapper;

import com.distribuidora.system_oficina.auth.dto.LoginResponse;
import com.distribuidora.system_oficina.employee.entity.Employee;
import com.distribuidora.system_oficina.role.RoleNameNormalizer;
import org.springframework.stereotype.Component;

@Component
public class AuthMapper {

    public LoginResponse toLoginResponse(String accessToken, long expiresInMs, Employee employee) {
        return new LoginResponse(
                accessToken,
                "Bearer",
                Math.max(1, (expiresInMs + 999) / 1000),
                employee.getId(),
                RoleNameNormalizer.authority(employee.getRole().getName()),
                employee.getName());
    }
}
