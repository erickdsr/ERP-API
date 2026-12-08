package com.distribuidora.system_oficina.stock.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Builder;

@Builder
public record StockRequestDTO(
        @NotNull(message = "O produto é obrigatório")
        @Positive
        @Schema(description = "ID do produto", example = "1")
        Long productId,

        @NotNull
        @PositiveOrZero
        @Schema(description = "Quantidade em estoque", example = "14")
        Integer quantity,

        @NotNull
        @PositiveOrZero
        @Schema(description = "Quantidade mínima", example = "5")
        Integer minQuantity,

        @Size(max = 50)
        @Schema(description = "Localização no estoque")
        String location) {
}
