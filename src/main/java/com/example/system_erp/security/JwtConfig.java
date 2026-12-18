package com.example.system_erp.security;

import java.util.List;
import java.nio.charset.StandardCharsets;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

import com.example.system_erp.employee.repository.EmployeeRepository;
import com.example.system_erp.role.RoleNameNormalizer;
import org.springframework.security.oauth2.jwt.BadJwtException;

@Configuration
public class JwtConfig {

    @Bean
    SecretKey jwtSecretKey(@Value("${jwt.secret}") String secret) {
        return new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    }

    @Bean
    JwtEncoder jwtEncoder(SecretKey jwtSecretKey) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(jwtSecretKey));
    }

    @Bean
    JwtDecoder jwtDecoder(SecretKey jwtSecretKey, EmployeeRepository employees) {
        var decoder = NimbusJwtDecoder.withSecretKey(jwtSecretKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
        return token -> {
            var jwt = decoder.decode(token);
            if (jwt.getSubject() == null) {
                throw new BadJwtException("Missing subject");
            }
            employees.findByEmail(jwt.getSubject())
                    .filter(e -> Boolean.TRUE.equals(e.getStatus()))
                    .filter(e -> e.getId().toString().equals(jwt.getClaimAsString("employee_id")))
                    .filter(e -> e.getUpdatedAt().toString().equals(jwt.getClaimAsString("account_version")))
                    .filter(e -> e.getRole() != null)
                    .map(e -> RoleNameNormalizer.authority(e.getRole().getName()))
                    .filter(authority -> !authority.isEmpty())
                    .filter(authority -> List.of(authority).equals(jwt.getClaimAsStringList("authorities")))
                    .orElseThrow(() -> new BadJwtException("Invalid account"));
            return jwt;
        };
    }
}
