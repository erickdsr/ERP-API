package com.distribuidora.system_oficina.client.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import lombok.Builder;

@Builder
public record ClientDetailsResponseDTO(
        @Schema(description = "ID do cliente") Integer id,
        @Schema(description = "Nome completo") String name,
        @Schema(description = "CPF ou CNPJ") String cpfCnpj,
        @Schema(description = "Tipo de cliente") String clientType,
        @Schema(description = "E-mail") String email,
        @Schema(description = "Telefone") String phone,
        @Schema(description = "Telefone secundário") String secondaryPhone,
        @Schema(description = "Endereço completo legado") String address,
        @Schema(description = "CEP") String zipCode,
        @Schema(description = "Rua") String street,
        @Schema(description = "Número") String number,
        @Schema(description = "Complemento") String complement,
        @Schema(description = "Bairro") String district,
        @Schema(description = "Cidade") String city,
        @Schema(description = "UF") String state,
        @Schema(description = "Observações") String notes,
        @Schema(description = "Status ativo") Boolean status,
        @Schema(description = "Data de criação") Instant createdAt,
        @Schema(description = "Data de atualização") Instant updatedAt) {
}
