package com.distribuidora.system_oficina.employee.service;

import com.distribuidora.system_oficina.deletion.DeletionReportDTO;
import com.distribuidora.system_oficina.deletion.enums.DeletionResource;
import com.distribuidora.system_oficina.deletion.DeletionResultDTO;
import com.distribuidora.system_oficina.deletion.DeletionService;
import com.distribuidora.system_oficina.employee.dto.EmployeeRequestDTO;
import com.distribuidora.system_oficina.employee.dto.EmployeeResponseDTO;
import com.distribuidora.system_oficina.employee.entity.Employee;
import com.distribuidora.system_oficina.employee.exception.EmployeeNotFoundException;
import com.distribuidora.system_oficina.employee.exception.EmployeeRoleNotFoundException;
import com.distribuidora.system_oficina.employee.mapper.EmployeeMapper;
import com.distribuidora.system_oficina.employee.repository.EmployeeRepository;
import com.distribuidora.system_oficina.employee.validator.EmployeeValidator;
import com.distribuidora.system_oficina.role.RoleNameNormalizer;
import com.distribuidora.system_oficina.role.entity.Role;
import com.distribuidora.system_oficina.role.repository.RoleRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    public List<EmployeeResponseDTO> list(boolean includeInactive) {
        return (includeInactive ? employeeRepository.findAll() : employeeRepository.findByStatus(true)).stream()
                .map(employeeMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public EmployeeResponseDTO findById(Integer id) {
        return employeeMapper.toResponse(findEmployee(id));
    }

    @Transactional
    public EmployeeResponseDTO create(EmployeeRequestDTO dto) {
        employeeValidator.validatePasswordForCreate(dto.password());
        Role role = findRoleByName(dto.roleName());
        Employee employee = employeeMapper.toEntity(dto, role, passwordEncoder.encode(dto.password()));
        employeeValidator.validateUniqueIdentity(employee);
        return employeeMapper.toResponse(employeeRepository.save(employee));
    }

    @Transactional
    public EmployeeResponseDTO update(Integer id, EmployeeRequestDTO dto) {
        Employee existing = findEmployee(id);
        Role role = findRoleByName(dto.roleName());
        employeeValidator.validateCanChangeRoleOrStatus(existing, role, dto.status());
        employeeValidator.validatePasswordForUpdate(dto.password());
        String encodedPassword = hasText(dto.password()) ? passwordEncoder.encode(dto.password()) : null;
        employeeMapper.updateEntity(existing, dto, role, encodedPassword);
        employeeValidator.validateUniqueIdentity(existing);
        return employeeMapper.toResponse(employeeRepository.save(existing));
    }

    @Transactional
    public DeletionResultDTO delete(Integer id) {
        Employee employee = findEmployee(id);
        employeeValidator.validateCanChangeRoleOrStatus(employee, null, false);
        return deletionService.delete(DeletionResource.EMPLOYEE, id);
    }

    @Transactional(readOnly = true)
    public DeletionReportDTO getDeletionReport(Integer id) {
        return deletionService.report(DeletionResource.EMPLOYEE, id);
    }

    private Employee findEmployee(Integer id) {
        return employeeRepository.findById(id).orElseThrow(() -> new EmployeeNotFoundException(id));
    }

    private Role findRoleByName(String roleName) {
        String normalizedRoleName = RoleNameNormalizer.normalize(roleName);
        return roleRepository.findAll().stream()
                .filter(role -> RoleNameNormalizer.normalize(role.getName()).equals(normalizedRoleName))
                .findFirst()
                .orElseThrow(() -> new EmployeeRoleNotFoundException(roleName));
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
