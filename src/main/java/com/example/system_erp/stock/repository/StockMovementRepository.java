package com.example.system_erp.stock.repository;

import java.util.Collection;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.system_erp.product.entity.Product;
import com.example.system_erp.stock.entity.StockMovement;
import com.example.system_erp.stock.enums.StockMovementType;

public interface StockMovementRepository extends JpaRepository<StockMovement, Integer> {
    
    List<StockMovement> findByProduct(Product product);
    List<StockMovement> findByProductId(Long productId);
    Page<StockMovement> findByProductId(Long productId, Pageable pageable);
    List<StockMovement> findByEmployeeId(Integer employeeId);
    List<StockMovement> findByType(StockMovementType type);
    long countByProductId(Long productId);
    long countByProductIdIn(Collection<Long> productIds);
    long countByEmployeeId(Integer employeeId);
    long countByPurchaseId(Integer purchaseId);

}
