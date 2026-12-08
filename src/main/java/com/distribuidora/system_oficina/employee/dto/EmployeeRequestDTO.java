package com.distribuidora.system_oficina.employee.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;

@Builder
public record EmployeeRequestDTO(
        @NotBlank
        @Size(max = 150)
        @Schema(description = "Nome completo", example = "João Silva")
        String name,

        @NotBlank
        @Size(max = 11)
        @Schema(description = "CPF", example = "12345678900")
        String cpf,

        @NotBlank
        @Size(max = 254)
        @Schema(description = "E-mail", example = "joao.silva@email.com")
        String email,

        @Size(max = 100)
        @Schema(description = "Senha; opcional ao atualizar")
        String password,

        @NotBlank
        @Size(max = 254)
        @Schema(description = "Nome do perfil", example = "ADMIN")
        String roleName,

        @Size(max = 20)
        @Schema(description = "Telefone")
        String phone,

        @NotNull
        @Schema(description = "Status ativo", example = "true")
        Boolean status) {
}
