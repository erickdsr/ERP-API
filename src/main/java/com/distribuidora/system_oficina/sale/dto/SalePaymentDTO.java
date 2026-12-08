package com.distribuidora.system_oficina.sale.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import lombok.Builder;

@Builder
public record SalePaymentDTO(
        @NotNull @Positive @Schema(description = "Método de pagamento", example = "1") Integer paymentMethodId,
        @NotNull @Positive @Schema(description = "Valor pago", example = "19.90") BigDecimal amount) {
}
