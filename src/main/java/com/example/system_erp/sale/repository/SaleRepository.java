package com.example.system_erp.sale.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.system_erp.sale.entity.Sale;
import com.example.system_erp.sale.enums.SaleStatus;

public interface SaleRepository extends JpaRepository <Sale, Integer> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Sale> findLockedById(Integer id);

    List <Sale> findByClientId(Integer clientId);
    List <Sale> findByEmployeeId(Integer employeeId);
    List <Sale> findByStatus(SaleStatus status);
    long countByClientId(Integer clientId);
    long countByEmployeeId(Integer employeeId);
    
}
