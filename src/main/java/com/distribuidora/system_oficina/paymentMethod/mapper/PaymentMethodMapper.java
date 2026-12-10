package com.distribuidora.system_oficina.paymentMethod.mapper;

import com.distribuidora.system_oficina.paymentMethod.dto.PaymentMethodResponse;
import com.distribuidora.system_oficina.paymentMethod.entity.PaymentMethod;
import org.springframework.stereotype.Component;

@Component
public class PaymentMethodMapper {

    public PaymentMethodResponse toResponse(PaymentMethod paymentMethod) {
        return PaymentMethodResponse.builder()
                .id(paymentMethod.getId())
                .name(paymentMethod.getName())
                .build();
    }
}
