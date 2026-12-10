package com.example.system_erp.deletion;

import com.example.system_erp.deletion.enums.DeletionMode;

public record DeletionResult(
        String entity,
        Long id,
        DeletionMode mode,
        String message,
        String detail,
        DeletionReport report) {
}
