package com.distribuidora.system_oficina.auth.mapper;

import com.distribuidora.system_oficina.auth.dto.LoginResponseDTO;
import com.distribuidora.system_oficina.employee.entity.Employee;
import com.distribuidora.system_oficina.role.RoleNameNormalizer;
import org.springframework.stereotype.Component;

@Component
public class AuthMapper {

    public LoginResponseDTO toLoginResponse(String accessToken, long expiresInMs, Employee employee) {
        return new LoginResponseDTO(
                accessToken,
                "Bearer",
                expiresInMs,
                employee.getId(),
                RoleNameNormalizer.authority(employee.getRole().getName()),
                employee.getName());
    }
}
