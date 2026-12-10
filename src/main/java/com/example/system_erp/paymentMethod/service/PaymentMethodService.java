package com.example.system_erp.paymentMethod.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import com.example.system_erp.paymentMethod.dto.PaymentMethodResponse;
import com.example.system_erp.paymentMethod.mapper.PaymentMethodMapper;
import com.example.system_erp.paymentMethod.repository.PaymentMethodRepository;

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
