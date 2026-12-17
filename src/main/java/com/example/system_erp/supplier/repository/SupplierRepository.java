package com.example.system_erp.supplier.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.system_erp.supplier.entity.Supplier;    

public interface SupplierRepository extends JpaRepository<Supplier, Integer> {

    @Lock(LockModeType.PESSIMISTIC_READ)
    Optional<Supplier> findLockedByIdAndStatusTrue(Integer id);

    
    Optional<Supplier> findByCnpj(String cnpj);
    Page<Supplier> findByStatus(Boolean status, Pageable pageable);
}
