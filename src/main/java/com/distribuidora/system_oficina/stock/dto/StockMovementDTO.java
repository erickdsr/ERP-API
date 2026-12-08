package com.distribuidora.system_oficina.stock.dto;

import com.distribuidora.system_oficina.stock.enums.StockMovementType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import lombok.Builder;

@Builder
public record StockMovementDTO(
        @Schema(description = "ID da movimentação") Integer id,
        @NotNull(message = "O produto é obrigatório")
        @Positive
        @Schema(description = "ID do produto") Long product,
        @NotNull(message = "O funcionário é obrigatório")
        @Positive
        @Schema(description = "ID do funcionário") Integer employee,
        @NotNull(message = "O tipo é obrigatório")
        @Schema(description = "Tipo de movimento") StockMovementType type,
        @Size(max = 255)
        @Schema(description = "Motivo") String reason,
        @Schema(description = "Quantidade movimentada") Integer quantity,
        @Schema(description = "Saldo anterior") Integer previousBalance,
        @Schema(description = "Saldo atual") Integer currentBalance,
        @Schema(description = "Data de criação") Instant createdAt) {
}
