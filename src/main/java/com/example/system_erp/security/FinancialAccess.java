package com.example.system_erp.security;

import org.springframework.security.core.context.SecurityContextHolder;

public final class FinancialAccess {
    private FinancialAccess() {}

    public static boolean canReadCosts() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.isAuthenticated() && auth.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_MANAGER".equals(authority.getAuthority()));
    }
}
