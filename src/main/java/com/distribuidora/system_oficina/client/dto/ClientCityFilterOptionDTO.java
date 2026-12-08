package com.distribuidora.system_oficina.client.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record ClientCityFilterOptionDTO(
        @Schema(description = "UF", example = "SP") String estado,
        @Schema(description = "Cidade", example = "Campinas") String cidade,
        @Schema(description = "Quantidade de clientes", example = "3") long quantidadeClientes) {
}
