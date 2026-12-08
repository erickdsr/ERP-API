package com.distribuidora.system_oficina.paymentMethod.mapper;

import com.distribuidora.system_oficina.paymentMethod.dto.PaymentMethodResponseDTO;
import com.distribuidora.system_oficina.paymentMethod.entity.PaymentMethod;
import org.springframework.stereotype.Component;

@Component
public class PaymentMethodMapper {

    public PaymentMethodResponseDTO toResponse(PaymentMethod paymentMethod) {
        return PaymentMethodResponseDTO.builder()
                .id(paymentMethod.getId())
                .name(paymentMethod.getName())
                .build();
    }
}
