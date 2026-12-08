package com.distribuidora.system_oficina.paymentMethod.controller;

import com.distribuidora.system_oficina.paymentMethod.dto.PaymentMethodResponseDTO;
import com.distribuidora.system_oficina.paymentMethod.service.PaymentMethodService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/payment-methods")
@Tag(name = "Payment Methods", description = "Payment method endpoints")
public class PaymentMethodController {

    private final PaymentMethodService paymentMethodService;

    @GetMapping
    @Operation(summary = "List payment methods", description = "Returns all available payment methods")
    public List<PaymentMethodResponseDTO> list() {
        return paymentMethodService.list();
    }
}
