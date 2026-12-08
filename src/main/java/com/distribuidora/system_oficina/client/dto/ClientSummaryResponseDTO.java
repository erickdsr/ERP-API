package com.distribuidora.system_oficina.client.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record ClientSummaryResponseDTO(
        @Schema(description = "Total de clientes ativos", example = "8") long activeCount,
        @Schema(description = "Total de clientes inativos", example = "2") long inactiveCount,
        @Schema(description = "Total de clientes", example = "10") long totalCount) {
}
