package com.distribuidora.system_oficina.stock.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import lombok.Builder;

@Builder
public record StockResponseDTO(
        @Schema(description = "ID do estoque") Integer id,
        @Schema(description = "ID do produto") Long productId,
        @Schema(description = "Quantidade") Integer quantity,
        @Schema(description = "Quantidade mínima") Integer minQuantity,
        @Schema(description = "Localização") String location,
        @Schema(description = "Data de atualização") Instant updatedAt) {
}
