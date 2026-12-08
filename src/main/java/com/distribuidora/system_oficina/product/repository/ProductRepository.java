package com.distribuidora.system_oficina.product.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import com.distribuidora.system_oficina.product.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findByBarCode(String barCode);
    Optional<Product> findByPartNumberIgnoreCase(String partNumber);

    @EntityGraph(attributePaths = {"category", "supplier"})
    Page<Product> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"category", "supplier"})
    Page<Product> findAllByActive(boolean active, Pageable pageable);

    List<Product> findAllByCategoryId(Integer categoryId);
    List<Product> findAllBySupplierId(Integer supplierId);
}
