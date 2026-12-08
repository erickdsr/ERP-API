package com.distribuidora.system_oficina.paymentMethod.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Builder
public record PaymentMethodResponseDTO(
        @Schema(description = "Payment method identifier")
        Integer id,

        @Schema(description = "Payment method name")
        String name) {
}
