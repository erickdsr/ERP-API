package com.example.system_erp.role;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.example.system_erp.role.RoleNameNormalizer;

class RoleNameNormalizerTest {

    @ParameterizedTest
    @CsvSource({
            "financial, FINANCIAL",
            "financeiro, FINANCIAL",
            "gerente, MANAGER",
            "manager, MANAGER",
            "estoquista, STOCK",
            "stock, STOCK",
            "vendedor, SALESPERSON",
            "salesperson, SALESPERSON",
            "comprador, BUYER",
            "buyer, BUYER"
    })
    void normalize_deveReconhecerAliasesDeRoles(String roleName, String expected) {
        assertEquals(expected, RoleNameNormalizer.normalize(roleName));
    }

    @ParameterizedTest
    @CsvSource({
            "financeiro, ROLE_FINANCIAL",
            "gerente, ROLE_MANAGER",
            "vendedor, ROLE_SALESPERSON",
            "estoquista, ROLE_STOCK",
            "comprador, ROLE_BUYER"
    })
    void authority_deveRetornarGrantedAuthorityCanonica(String roleName, String expected) {
        assertEquals(expected, RoleNameNormalizer.authority(roleName));
    }
}
