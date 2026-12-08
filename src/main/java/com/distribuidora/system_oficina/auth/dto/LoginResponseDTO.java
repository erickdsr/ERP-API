package com.distribuidora.system_oficina.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record LoginResponseDTO(
        @Schema(description = "Access token OAuth2", example = "eyJhbGciOiJSUzI1NiJ9...") String accessToken,
        @Schema(description = "Tipo do token", example = "Bearer") String tokenType,
        @Schema(description = "Expiração em milissegundos", example = "86400000") Long expiresIn,
        @Schema(description = "ID do funcionário") Integer employeeId,
        @Schema(description = "Papel do usuário") String role,
        @Schema(description = "Nome do usuário") String name) {
}
