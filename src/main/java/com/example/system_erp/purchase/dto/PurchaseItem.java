package com.example.system_erp.purchase.dto;

import jakarta.validation.constraints.Digits;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import lombok.Builder;

@Builder
public record PurchaseItem(
        @NotNull(message = "O produto é obrigatório")
        @Positive
        @Schema(description = "ID do produto", example = "1")
        Long productId,

        @NotNull(message = "A quantidade é obrigatória")
        @Positive
        @Schema(description = "Quantidade do produto", example = "5")
        Integer quantity,

        @NotNull(message = "O custo unitário é obrigatório")
        @Positive
        @Schema(description = "Custo unitário", example = "12.50")
        @Digits(integer = 17, fraction = 2) BigDecimal unitCost,

        @Schema(description = "Subtotal do item", example = "62.50")
        BigDecimal subtotal) {
}
