package com.distribuidora.system_oficina.sale.dto;

import com.distribuidora.system_oficina.sale.enums.SaleStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import lombok.Builder;

@Builder
public record SaleResponseDTO(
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
        List<SaleItemDTO> items,
        List<SalePaymentDTO> payments) {
}
