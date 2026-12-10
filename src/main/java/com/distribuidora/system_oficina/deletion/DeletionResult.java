package com.distribuidora.system_oficina.deletion;

public record DeletionResult(
        String entity,
        Long id,
        DeletionMode mode,
        String message,
        String detail,
        DeletionReport report) {
}
