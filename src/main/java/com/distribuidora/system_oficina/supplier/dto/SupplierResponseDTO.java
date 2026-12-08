package com.distribuidora.system_oficina.supplier.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import lombok.Builder;

@Builder
public record SupplierResponseDTO(
        @Schema(description = "ID do fornecedor") Integer id,
        @Schema(description = "Nome principal exibido") String name,
        @Schema(description = "Razão social") String legalName,
        @Schema(description = "Nome fantasia") String tradeName,
        @Schema(description = "CNPJ") String cnpj,
        @Schema(description = "Inscrição estadual") String stateRegistration,
        @Schema(description = "Responsável comercial") String contactName,
        @Schema(description = "E-mail") String email,
        @Schema(description = "Telefone") String phone,
        @Schema(description = "Endereço completo legado") String address,
        @Schema(description = "CEP") String zipCode,
        @Schema(description = "Rua") String street,
        @Schema(description = "Número") String number,
        @Schema(description = "Bairro") String district,
        @Schema(description = "Complemento") String complement,
        @Schema(description = "Cidade") String city,
        @Schema(description = "UF") String state,
        @Schema(description = "Status") Boolean status,
        @Schema(description = "Data de criação") Instant createdAt,
        @Schema(description = "Data de atualização") Instant updatedAt) {
}
