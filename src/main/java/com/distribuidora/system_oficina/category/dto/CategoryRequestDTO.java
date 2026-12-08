package com.distribuidora.system_oficina.category.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;

@Builder
public record CategoryRequestDTO(
        @NotBlank
        @Size(max = 100)
        @Schema(description = "Nome da categoria", example = "Eletrônicos")
        String name,

        @Size(max = 255)
        @Schema(description = "Descrição da categoria", example = "Peças eletrônicas")
        String description,

        @Schema(description = "Status ativo da categoria", example = "true")
        Boolean status) {
}
