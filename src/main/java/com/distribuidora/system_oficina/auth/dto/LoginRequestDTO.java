package com.distribuidora.system_oficina.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequestDTO(
        @Email @NotBlank @Schema(description = "Email do usuário", example = "usuario@email.com") String email,
        @NotBlank @Schema(description = "Senha do usuário", example = "123456") String password) {
}
