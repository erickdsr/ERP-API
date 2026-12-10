package com.example.system_erp.paymentMethod.repository;


import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.system_erp.paymentMethod.entity.PaymentMethod;

public interface PaymentMethodRepository extends JpaRepository <PaymentMethod, Integer> {
    
    Optional<PaymentMethod> findByName(String name);
    
}
