package com.distribuidora.system_oficina.employee.validator;

import com.distribuidora.system_oficina.employee.entity.Employee;
import com.distribuidora.system_oficina.employee.exception.DuplicateEmployeeValueException;
import com.distribuidora.system_oficina.employee.exception.EmployeeBusinessRuleException;
import com.distribuidora.system_oficina.employee.repository.EmployeeRepository;
import com.distribuidora.system_oficina.role.RoleNameNormalizer;
import com.distribuidora.system_oficina.role.entity.Role;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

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

    public void validateCanChangeRoleOrStatus(Employee employee, Role nextRole, Boolean nextStatus) {
        Role currentRole = employee.getRole();
        if (currentRole == null || !isAdmin(currentRole)) {
            return;
        }

        boolean remainsAdmin = nextRole != null && isAdmin(nextRole);
        boolean remainsActive = nextStatus == null || Boolean.TRUE.equals(nextStatus);
        if (remainsAdmin && remainsActive) {
            return;
        }

        if (employeeRepository.countByRoleAndStatus(currentRole, true) <= 1) {
            throw new EmployeeBusinessRuleException(
                    "O ultimo administrador ativo nao pode ser removido ou desativado.");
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

    private boolean isAdmin(Role role) {
        return RoleNameNormalizer.normalize(role.getName()).equals(RoleNameNormalizer.ADMIN);
    }
}
