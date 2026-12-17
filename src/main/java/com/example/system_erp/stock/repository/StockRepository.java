package com.example.system_erp.stock.repository;

import java.util.Collection;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.example.system_erp.product.entity.Product;
import com.example.system_erp.stock.entity.Stock;

public interface StockRepository extends JpaRepository<Stock, Integer> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Stock> findLockedById(Integer id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Stock> findByProduct(Product product);
    Optional<Stock> findByProductId(Long productId);
    @Query("select stock from Stock stock where stock.quantity < stock.minQuantity")
    Page<Stock> findLowStock(Pageable pageable);
    long countByProductId(Long productId);
    long countByProductIdIn(Collection<Long> productIds);
}
