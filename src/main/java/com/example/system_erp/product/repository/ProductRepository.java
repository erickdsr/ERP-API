package com.example.system_erp.product.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.system_erp.product.entity.Product;

import org.springframework.data.jpa.repository.EntityGraph;

public interface ProductRepository extends JpaRepository<Product, Long> {

    @Lock(LockModeType.PESSIMISTIC_READ)
    List<Product> findByIdInAndActiveTrueOrderByIdAsc(List<Long> ids);


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Product> findLockedById(Long id);

    Optional<Product> findByBarCode(String barCode);
    Optional<Product> findByPartNumberIgnoreCase(String partNumber);

    @EntityGraph(attributePaths = {"category", "supplier"})
    Page<Product> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"category", "supplier"})
    Page<Product> findAllByActive(boolean active, Pageable pageable);

    List<Product> findAllByCategoryId(Integer categoryId);
    List<Product> findAllBySupplierId(Integer supplierId);
}
