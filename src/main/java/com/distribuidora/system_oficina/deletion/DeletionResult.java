package com.distribuidora.system_oficina.deletion;

import com.distribuidora.system_oficina.deletion.enums.DeletionMode;

public record DeletionResult(
        String entity,
        Long id,
        DeletionMode mode,
        String message,
        String detail,
        DeletionReport report) {
}
