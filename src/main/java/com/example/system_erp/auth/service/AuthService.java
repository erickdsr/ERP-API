package com.example.system_erp.auth.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import com.example.system_erp.auth.dto.LoginRequest;
import com.example.system_erp.auth.dto.LoginResponse;
import com.example.system_erp.auth.exception.AuthenticatedEmployeeNotFoundException;
import com.example.system_erp.auth.mapper.AuthMapper;
import com.example.system_erp.employee.entity.Employee;
import com.example.system_erp.employee.repository.EmployeeRepository;
import com.example.system_erp.security.JwtService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final EmployeeRepository employeeRepository;
    private final AuthMapper authMapper;

    public LoginResponse authenticate(LoginRequest request) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        Employee employee = employeeRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new AuthenticatedEmployeeNotFoundException(authentication.getName()));
        String token = jwtService.generateToken(authentication.getPrincipal(), employee.getId(), employee.getUpdatedAt());

        return authMapper.toLoginResponse(token, jwtService.getExpiration(), employee);
    }
}
