package com.example.system_erp.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import com.example.system_erp.security.JwtService;
import com.nimbusds.jose.jwk.source.ImmutableSecret;

class JwtServiceTest {

    @Test
    void generateToken_deveIncluirRoleEAuthoritiesCanonicas() {
        SecretKey secretKey = new SecretKeySpec(
                "12345678901234567890123456789012".getBytes(java.nio.charset.StandardCharsets.UTF_8),
                "HmacSHA256");
        JwtEncoder jwtEncoder = new NimbusJwtEncoder(new ImmutableSecret<>(secretKey));
        JwtDecoder jwtDecoder = NimbusJwtDecoder.withSecretKey(secretKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
        JwtService jwtService = new JwtService(jwtEncoder, 3_600_000L);

        UserDetails userDetails = User.withUsername("admin@email.com")
                .password("password")
                .authorities("ROLE_MANAGER")
                .build();

        String token = jwtService.generateToken(userDetails, 42, java.time.Instant.now());
        Jwt claims = jwtDecoder.decode(token);

        assertEquals("admin@email.com", claims.getSubject());
        assertEquals("42", claims.getClaimAsString("employee_id"));
        assertEquals("ROLE_MANAGER", claims.getClaimAsString("role"));
        assertTrue(claims.getClaimAsStringList("authorities").contains("ROLE_MANAGER"));
        assertTrue(claims.getExpiresAt().isAfter(java.time.Instant.now()));
    }
}
