package com.example.system_erp.purchase.dto;

import java.util.Map;

import com.example.system_erp.purchase.enums.PurchaseDeletionAction;

public record PurchaseDeletionResponse(
        boolean success,
        PurchaseDeletionAction action,
        String message,
        Map<String, Long> dependencies) {
}
