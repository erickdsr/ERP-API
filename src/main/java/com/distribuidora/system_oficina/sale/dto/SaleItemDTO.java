package com.distribuidora.system_oficina.sale.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import lombok.Builder;

@Builder
public record SaleItemDTO(
        @NotNull @Positive @Schema(description = "ID do produto", example = "5") Long productId,
        @NotNull @Positive @Schema(description = "Quantidade", example = "7") Integer quantity,
        @Positive @Schema(description = "Preço unitário", example = "25.50") BigDecimal unitPrice,
        @PositiveOrZero @Schema(description = "Desconto", example = "10.00") BigDecimal discount,
        @PositiveOrZero @Schema(description = "Subtotal calculado", example = "234.00") BigDecimal subtotal) {
}
