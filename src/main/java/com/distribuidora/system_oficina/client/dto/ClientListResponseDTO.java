package com.distribuidora.system_oficina.client.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import lombok.Builder;

@Builder
public record ClientListResponseDTO(
        @Schema(description = "ID do cliente") Integer id,
        @Schema(description = "Nome completo") String name,
        @Schema(description = "CPF ou CNPJ") String cpfCnpj,
        @Schema(description = "Tipo de cliente") String clientType,
        @Schema(description = "E-mail") String email,
        @Schema(description = "Telefone") String phone,
        @Schema(description = "Cidade") String city,
        @Schema(description = "UF") String state,
        @Schema(description = "Status ativo") Boolean status,
        @Schema(description = "Data de criação") Instant createdAt,
        @Schema(description = "Data de atualização") Instant updatedAt) {
}
