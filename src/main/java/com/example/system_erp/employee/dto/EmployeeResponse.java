package com.example.system_erp.employee.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import lombok.Builder;

@Builder
public record EmployeeResponse(
        @Schema(description = "ID do funcionário") Integer id,
        @Schema(description = "Nome completo") String name,
        @Schema(description = "CPF") String cpf,
        @Schema(description = "E-mail") String email,
        @Schema(description = "Telefone") String phone,
        @Schema(description = "Nome do perfil") String roleName,
        @Schema(description = "Status ativo") Boolean status,
        @Schema(description = "Gerente proprietário") boolean owner,
        @Schema(description = "Data de criação") Instant createdAt,
        @Schema(description = "Data de atualização") Instant updatedAt) {
}
