package com.example.system_erp.purchase.repository;

import java.util.Collection;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.system_erp.purchase.entity.PurchaseItem;

public interface PurchaseItemRepository extends JpaRepository<PurchaseItem, Integer> {

    long countByPurchaseId(Integer purchaseId);

    long countByPurchaseIdIn(Collection<Integer> purchaseIds);

    long countByProductIdIn(Collection<Long> productIds);
}
