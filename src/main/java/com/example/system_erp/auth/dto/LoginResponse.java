package com.example.system_erp.auth.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

public record LoginResponse(
        @JsonProperty("access_token")
        @Schema(description = "OAuth2 Bearer access token", example = "eyJhbGciOiJIUzI1NiJ9...") String accessToken,
        @JsonProperty("token_type")
        @Schema(description = "Tipo do token", example = "Bearer") String tokenType,
        @JsonProperty("expires_in")
        @Schema(description = "Validade do token em segundos", example = "86400") Long expiresIn,
        @Schema(description = "Employee ID") Integer employeeId,
        @Schema(description = "User role") String role,
        @Schema(description = "User name") String name,
        @Schema(description = "Gerente proprietário") boolean owner) {
}
