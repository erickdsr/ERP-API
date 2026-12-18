package com.example.system_erp;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest(properties = {
        "spring.sql.init.mode=always",
        "spring.sql.init.schema-locations=file:./data/schema.sql",
        "spring.jpa.hibernate.ddl-auto=validate"
})
@ActiveProfiles("test")
@Testcontainers
class PostgresSchemaIntegrationTest {

    @Container
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

    @DynamicPropertySource
    static void postgresProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.datasource.driver-class-name", () -> "org.postgresql.Driver");
    }

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    PasswordEncoder passwordEncoder;

    @Test
    void initializesSchemaAndOwner() {
        assertThat(jdbc.queryForList("select name from roles", String.class))
                .containsExactlyInAnyOrder("MANAGER", "STOCK", "BUYER", "SALESPERSON");
        assertThat(jdbc.queryForObject("select count(*) from payment_methods", Long.class)).isEqualTo(1);
        assertThat(jdbc.queryForObject("select count(*) from employees where owner and status", Long.class))
                .isEqualTo(1);
        String hash = jdbc.queryForObject(
                "select password from employees where email = 'owner@erp.local'", String.class);
        assertThat(passwordEncoder.matches("ERP@2026!", hash)).isTrue();
        assertThat(jdbc.queryForObject("""
                select count(*) from information_schema.columns
                where table_name = 'stock_movements' and column_name = 'purchase_id'
                """, Long.class)).isEqualTo(1);
    }
}
