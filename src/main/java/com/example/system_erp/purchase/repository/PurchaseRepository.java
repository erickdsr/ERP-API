package com.example.system_erp.purchase.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.example.system_erp.purchase.entity.Purchase;

public interface PurchaseRepository extends JpaRepository<Purchase, Integer> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Purchase> findLockedById(Integer id);

    List<Purchase> findBySupplierId(Integer supplierId);

    @Query("select purchase from Purchase purchase where purchase.active = true or purchase.active is null")
    List<Purchase> findActive();

    long countByEmployeeId(Integer employeeId);
}

