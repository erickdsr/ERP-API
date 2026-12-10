package com.example.system_erp.supplier.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.system_erp.supplier.entity.Supplier;    

public interface SupplierRepository extends JpaRepository<Supplier, Integer> {
    
    Optional<Supplier> findByCnpj(String cnpj);
    List<Supplier> findAllByOrderByNameAsc();
    List<Supplier> findByStatusOrderByNameAsc(Boolean status);
}
