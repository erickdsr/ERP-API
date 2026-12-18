package com.example.system_erp.employee.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.system_erp.deletion.DeletionReport;
import com.example.system_erp.deletion.DeletionResult;
import com.example.system_erp.deletion.DeletionService;
import com.example.system_erp.deletion.enums.DeletionResource;
import com.example.system_erp.employee.dto.EmployeeRequest;
import com.example.system_erp.employee.dto.EmployeeResponse;
import com.example.system_erp.employee.entity.Employee;
import com.example.system_erp.employee.exception.EmployeeNotFoundException;
import com.example.system_erp.employee.exception.EmployeeRoleNotFoundException;
import com.example.system_erp.employee.mapper.EmployeeMapper;
import com.example.system_erp.employee.repository.EmployeeRepository;
import com.example.system_erp.employee.validator.EmployeeValidator;
import com.example.system_erp.role.RoleNameNormalizer;
import com.example.system_erp.role.entity.Role;
import com.example.system_erp.role.repository.RoleRepository;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmployeeMapper employeeMapper;
    private final EmployeeValidator employeeValidator;
    private final DeletionService deletionService;

    @Transactional(readOnly = true)
    public Page<EmployeeResponse> list(boolean includeInactive, Pageable pageable) {
        return (includeInactive ? employeeRepository.findAll(pageable) : employeeRepository.findByStatus(true, pageable))
                .map(employeeMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public EmployeeResponse findById(Integer id) {
        return employeeMapper.toResponse(findEmployee(id));
    }

    @Transactional
    public EmployeeResponse create(EmployeeRequest dto) {
        employeeValidator.validatePasswordForCreate(dto.password());
        Role role = findRoleByName(dto.roleName());
        employeeValidator.validateManagement(null, role, null);
        Employee employee = employeeMapper.toEntity(dto, role, passwordEncoder.encode(dto.password()));
        employeeValidator.validateUniqueIdentity(employee);
        return employeeMapper.toResponse(employeeRepository.save(employee));
    }

    @Transactional
    public EmployeeResponse update(Integer id, EmployeeRequest dto) {
        Employee existing = employeeRepository.findByIdForUpdate(id).orElseThrow(() -> new EmployeeNotFoundException(id));
        Role role = findRoleByName(dto.roleName());
        employeeValidator.validateManagement(existing, role, dto.status());
        employeeValidator.validatePasswordForUpdate(dto.password());
        String encodedPassword = hasText(dto.password()) ? passwordEncoder.encode(dto.password()) : null;
        employeeMapper.updateEntity(existing, dto, role, encodedPassword);
        employeeValidator.validateUniqueIdentity(existing);
        return employeeMapper.toResponse(employeeRepository.save(existing));
    }

    @Transactional
    public DeletionResult delete(Integer id) {
        Employee employee = employeeRepository.findByIdForUpdate(id).orElseThrow(() -> new EmployeeNotFoundException(id));
        employeeValidator.validateManagement(employee, null, false);
        return deletionService.delete(DeletionResource.EMPLOYEE, id);
    }

    @Transactional(readOnly = true)
    public DeletionReport getDeletionReport(Integer id) {
        return deletionService.report(DeletionResource.EMPLOYEE, id);
    }

    private Employee findEmployee(Integer id) {
        return employeeRepository.findById(id).orElseThrow(() -> new EmployeeNotFoundException(id));
    }

    private Role findRoleByName(String roleName) {
        String normalizedRoleName = RoleNameNormalizer.normalize(roleName);
        if (normalizedRoleName.isEmpty()) {
            throw new EmployeeRoleNotFoundException(roleName);
        }
        return roleRepository.findAll().stream()
                .filter(role -> RoleNameNormalizer.normalize(role.getName()).equals(normalizedRoleName))
                .findFirst()
                .orElseThrow(() -> new EmployeeRoleNotFoundException(roleName));
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
