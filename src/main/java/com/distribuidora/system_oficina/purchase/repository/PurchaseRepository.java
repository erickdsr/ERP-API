package com.distribuidora.system_oficina.purchase.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import com.distribuidora.system_oficina.purchase.entity.Purchase;

public interface PurchaseRepository extends JpaRepository<Purchase, Integer> {

    List<Purchase> findBySupplierId(Integer supplierId);

    @Query("select purchase from Purchase purchase where purchase.active = true or purchase.active is null")
    List<Purchase> findActivePurchases();

    long countByEmployeeId(Integer employeeId);
}

