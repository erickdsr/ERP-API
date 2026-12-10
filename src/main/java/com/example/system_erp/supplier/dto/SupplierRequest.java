package com.example.system_erp.supplier.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Builder;

@Builder
public record SupplierRequest(
        @NotBlank
        @Size(max = 150)
        @Schema(description = "Nome exibido do fornecedor", example = "Fornecedor Exemplo")
        String name,

        @NotBlank
        @Size(max = 180)
        @Schema(description = "Razão social", example = "Fornecedor Exemplo Ltda.")
        String legalName,

        @NotBlank
        @Size(max = 150)
        @Schema(description = "Nome fantasia", example = "Fornecedor Exemplo")
        String tradeName,

        @NotBlank
        @Size(max = 18)
        @Pattern(regexp = "^(?:\\D*\\d){14}\\D*$", message = "CNPJ deve conter 14 dígitos")
        @Schema(description = "CNPJ do fornecedor", example = "46.000.000/0001-00")
        String cnpj,

        @Size(max = 30)
        @Schema(description = "Inscrição estadual")
        String stateRegistration,

        @NotBlank
        @Size(max = 120)
        @Schema(description = "Responsável comercial")
        String contactName,

        @NotBlank
        @Email
        @Size(max = 254)
        @Schema(description = "E-mail do fornecedor")
        String email,

        @NotBlank
        @Size(max = 20)
        @Pattern(regexp = "^(?:\\D*\\d){10,11}\\D*$", message = "Telefone deve conter DDD e 10 ou 11 dígitos")
        @Schema(description = "Telefone do fornecedor")
        String phone,

        @Size(max = 255)
        @Schema(description = "Endereço completo legado")
        String address,

        @NotBlank
        @Size(max = 9)
        @Pattern(regexp = "^(?:\\D*\\d){8}\\D*$", message = "CEP deve conter 8 dígitos")
        @Schema(description = "CEP")
        String zipCode,

        @NotBlank
        @Size(max = 150)
        @Schema(description = "Rua")
        String street,

        @NotBlank
        @Size(max = 20)
        @Schema(description = "Número")
        String number,

        @NotBlank
        @Size(max = 100)
        @Schema(description = "Bairro")
        String district,

        @Size(max = 120)
        @Schema(description = "Complemento")
        String complement,

        @NotBlank
        @Size(max = 100)
        @Schema(description = "Cidade")
        String city,

        @NotBlank
        @Size(min = 2, max = 2)
        @Pattern(
                regexp = "^(AC|AL|AP|AM|BA|CE|DF|ES|GO|MA|MT|MS|MG|PA|PB|PR|PE|PI|RJ|RN|RS|RO|RR|SC|SP|SE|TO)$",
                message = "Estado deve conter uma UF válida")
        @Schema(description = "UF")
        String state,

        @NotNull
        @Schema(description = "Status do fornecedor", example = "true")
        Boolean status) {
}
