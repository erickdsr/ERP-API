package com.example.system_erp.paymentMethod.mapper;

import org.springframework.stereotype.Component;

import com.example.system_erp.paymentMethod.dto.PaymentMethodResponse;
import com.example.system_erp.paymentMethod.entity.PaymentMethod;

@Component
public class PaymentMethodMapper {

    public PaymentMethodResponse toResponse(PaymentMethod paymentMethod) {
        return PaymentMethodResponse.builder()
                .id(paymentMethod.getId())
                .name(paymentMethod.getName())
                .build();
    }
}
