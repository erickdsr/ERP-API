package com.example.system_erp.employee.validator;

import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import com.example.system_erp.employee.entity.Employee;
import com.example.system_erp.employee.exception.DuplicateEmployeeValueException;
import com.example.system_erp.employee.exception.EmployeeBusinessRuleException;
import com.example.system_erp.employee.repository.EmployeeRepository;
import com.example.system_erp.role.RoleNameNormalizer;
import com.example.system_erp.role.entity.Role;

@Component
@RequiredArgsConstructor
public class EmployeeValidator {

    private final EmployeeRepository employeeRepository;

    public void validatePasswordForCreate(String rawPassword) {
        if (!StringUtils.hasText(rawPassword)) {
            throw new EmployeeBusinessRuleException("Password is required to create an employee");
        }
        validatePasswordLength(rawPassword);
    }

    public void validatePasswordForUpdate(String rawPassword) {
        if (StringUtils.hasText(rawPassword)) {
            validatePasswordLength(rawPassword);
        }
    }

    public void validateUniqueIdentity(Employee employee) {
        validateUniqueIdentity(employee, employee.getId());
    }

    public void validateManagement(Employee employee, Role nextRole, Boolean nextStatus) {
        boolean ownerTarget = employee != null && employee.isOwner();
        boolean managerTarget = employee != null && isManager(employee.getRole());
        if (!ownerTarget && !managerTarget && !isManager(nextRole)) {
            return;
        }

        if (!isAuthenticatedOwner(ownerTarget ? employee : null)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Somente o proprietário pode gerenciar contas de gerente.");
        }

        if (ownerTarget && (!isManager(nextRole) || Boolean.FALSE.equals(nextStatus))) {
            throw new EmployeeBusinessRuleException(
                    "O proprietário deve permanecer ativo com o perfil de gerente.");
        }
    }

    private void validateUniqueIdentity(Employee employee, Integer currentEmployeeId) {
        employeeRepository.findByEmail(employee.getEmail())
                .filter(existing -> !Objects.equals(existing.getId(), currentEmployeeId))
                .ifPresent(existing -> {
                    throw new DuplicateEmployeeValueException("E-mail ja cadastrado.");
                });
        employeeRepository.findByCpf(employee.getCpf())
                .filter(existing -> !Objects.equals(existing.getId(), currentEmployeeId))
                .ifPresent(existing -> {
                    throw new DuplicateEmployeeValueException("CPF ja cadastrado.");
                });
    }

    private void validatePasswordLength(String password) {
        if (password.length() < 6 || password.length() > 100) {
            throw new EmployeeBusinessRuleException("Password must contain between 6 and 100 characters");
        }
    }

    private boolean isAuthenticatedOwner(Employee target) {
        if (!(SecurityContextHolder.getContext().getAuthentication() instanceof JwtAuthenticationToken authentication)) {
            return false;
        }

        String employeeId = authentication.getToken().getClaimAsString("employee_id");
        if (employeeId == null) {
            return false;
        }

        Employee actor = target == null
                ? employeeRepository.findByEmail(authentication.getName()).orElse(null)
                : target;
        return actor != null
                && employeeId.equals(actor.getId().toString())
                && actor.isOwner()
                && Boolean.TRUE.equals(actor.getStatus())
                && isManager(actor.getRole());
    }

    private boolean isManager(Role role) {
        return role != null && RoleNameNormalizer.MANAGER.equals(RoleNameNormalizer.normalize(role.getName()));
    }
}
