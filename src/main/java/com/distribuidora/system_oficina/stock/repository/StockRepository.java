package com.distribuidora.system_oficina.stock.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import com.distribuidora.system_oficina.product.entity.Product;
import com.distribuidora.system_oficina.stock.entity.Stock;

public interface StockRepository extends JpaRepository<Stock, Integer> {

    Optional<Stock> findByProduct(Product product);
    Optional<Stock> findByProductId(Long productId);
    @Query("select stock from Stock stock where stock.quantity < stock.minQuantity")
    List<Stock> findLowStock();
    long countByProductId(Long productId);
    long countByProductIdIn(Collection<Long> productIds);
}
