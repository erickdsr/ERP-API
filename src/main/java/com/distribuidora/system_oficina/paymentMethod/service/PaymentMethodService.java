package com.distribuidora.system_oficina.paymentMethod.service;

import com.distribuidora.system_oficina.paymentMethod.dto.PaymentMethodResponseDTO;
import com.distribuidora.system_oficina.paymentMethod.entity.PaymentMethod;
import com.distribuidora.system_oficina.paymentMethod.mapper.PaymentMethodMapper;
import com.distribuidora.system_oficina.paymentMethod.repository.PaymentMethodRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PaymentMethodService {

    private static final String DEFAULT_METHOD = "PIX";

    private final PaymentMethodRepository paymentMethodRepository;
    private final PaymentMethodMapper paymentMethodMapper;

    @Transactional
    public List<PaymentMethodResponseDTO> list() {
        ensureDefaultPaymentMethod();
        return paymentMethodRepository.findAll().stream()
                .map(paymentMethodMapper::toResponse)
                .toList();
    }

    private void ensureDefaultPaymentMethod() {
        if (paymentMethodRepository.findByName(DEFAULT_METHOD).isEmpty()) {
            paymentMethodRepository.save(new PaymentMethod(null, DEFAULT_METHOD));
        }
    }
}
