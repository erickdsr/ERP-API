package com.distribuidora.system_oficina.client.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Builder;

@Builder
public record ClientRequestDTO(
        @NotBlank
        @Size(max = 150)
        @Schema(description = "Nome completo", example = "Maria Silva")
        String name,

        @NotBlank
        @Size(max = 20)
        @Pattern(regexp = "^(\\d{11}|\\d{14})$", message = "CPF/CNPJ deve conter 11 ou 14 dígitos")
        @Schema(description = "CPF ou CNPJ", example = "12345678900")
        String cpfCnpj,

        @Size(max = 254)
        @Schema(description = "E-mail")
        String email,

        @NotBlank
        @Size(max = 254)
        @Schema(description = "Tipo de cliente", example = "PF")
        String clientType,

        @NotBlank
        @Size(max = 20)
        @Schema(description = "Telefone")
        String phone,

        @Size(max = 20)
        @Schema(description = "Telefone secundário")
        String secondaryPhone,

        @Size(max = 255)
        @Schema(description = "Endereço completo legado")
        String address,

        @Size(max = 8)
        @Pattern(regexp = "^(\\d{8})?$", message = "CEP deve conter 8 dígitos")
        @Schema(description = "CEP")
        String zipCode,

        @Size(max = 150)
        @Schema(description = "Rua")
        String street,

        @Size(max = 20)
        @Schema(description = "Número")
        String number,

        @Size(max = 120)
        @Schema(description = "Complemento")
        String complement,

        @Size(max = 100)
        @Schema(description = "Bairro")
        String district,

        @Size(max = 100)
        @Schema(description = "Cidade")
        String city,

        @Size(max = 100)
        @Pattern(
                regexp = "^(AC|AL|AP|AM|BA|CE|DF|ES|GO|MA|MT|MS|MG|PA|PB|PR|PE|PI|RJ|RN|RS|RO|RR|SC|SP|SE|TO)?$",
                message = "Estado deve conter uma UF brasileira válida")
        @Schema(description = "UF")
        String state,

        @NotNull
        @Schema(description = "Status ativo", example = "true")
        Boolean status,

        @Size(max = 1000)
        @Schema(description = "Observações")
        String notes) {
}
