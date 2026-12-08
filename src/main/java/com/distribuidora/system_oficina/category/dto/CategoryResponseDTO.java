package com.distribuidora.system_oficina.category.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import lombok.Builder;

@Builder
public record CategoryResponseDTO(
        @Schema(description = "ID da categoria", example = "1")
        Integer id,

        @Schema(description = "Nome da categoria")
        String name,

        @Schema(description = "Descrição da categoria")
        String description,

        @Schema(description = "Status ativo da categoria")
        Boolean status,

        @Schema(description = "Data de criação")
        Instant createdAt) {
}
