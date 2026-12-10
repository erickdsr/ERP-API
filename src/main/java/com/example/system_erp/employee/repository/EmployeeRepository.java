package com.example.system_erp.employee.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.system_erp.employee.entity.Employee;
import com.example.system_erp.role.entity.Role;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Integer>{

    @EntityGraph(attributePaths = "role")
    Optional<Employee> findByEmail(String email);
    Optional<Employee> findByCpf(String cpf);
    List<Employee> findByStatus(Boolean status);
    long countByRoleAndStatus(Role role, Boolean status);
}
