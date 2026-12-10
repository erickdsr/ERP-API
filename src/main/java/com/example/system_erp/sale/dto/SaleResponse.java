package com.example.system_erp.sale.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import com.example.system_erp.sale.enums.SaleStatus;

import lombok.Builder;

@Builder
public record SaleResponse(
        @Schema(description = "ID da venda") Integer id,
        Integer clientId,
        String clientName,
        Integer employeeId,
        String employeeName,
        BigDecimal total,
        BigDecimal discount,
        SaleStatus status,
        String notes,
        Instant createdAt,
        Instant updatedAt,
        List<SaleItem> items,
        List<SalePayment> payments) {
}
