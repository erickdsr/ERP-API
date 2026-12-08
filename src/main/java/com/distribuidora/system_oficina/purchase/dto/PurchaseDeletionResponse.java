package com.distribuidora.system_oficina.purchase.dto;

import java.util.Map;
import com.distribuidora.system_oficina.purchase.enums.PurchaseDeletionAction;

public record PurchaseDeletionResponse(
        boolean success,
        PurchaseDeletionAction action,
        String message,
        Map<String, Long> dependencies) {
}
