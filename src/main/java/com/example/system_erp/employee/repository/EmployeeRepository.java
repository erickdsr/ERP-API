package com.example.system_erp.employee.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.system_erp.employee.entity.Employee;
import jakarta.persistence.LockModeType;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Integer>{

    @EntityGraph(attributePaths = "role")
    Optional<Employee> findByEmail(String email);
    Optional<Employee> findByCpf(String cpf);
    List<Employee> findByStatus(Boolean status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select employee from Employee employee where employee.id = :id")
    Optional<Employee> findByIdForUpdate(@Param("id") Integer id);
}
