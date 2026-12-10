package com.distribuidora.system_oficina.paymentMethod.service;

import com.distribuidora.system_oficina.paymentMethod.dto.PaymentMethodResponse;
import com.distribuidora.system_oficina.paymentMethod.mapper.PaymentMethodMapper;
import com.distribuidora.system_oficina.paymentMethod.repository.PaymentMethodRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PaymentMethodService {

    private final PaymentMethodRepository paymentMethodRepository;
    private final PaymentMethodMapper paymentMethodMapper;

    public List<PaymentMethodResponse> list() {
        return paymentMethodRepository.findAll().stream()
                .map(paymentMethodMapper::toResponse)
                .toList();
    }

}
