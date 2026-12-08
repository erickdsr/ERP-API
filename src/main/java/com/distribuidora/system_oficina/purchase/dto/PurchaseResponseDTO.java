package com.distribuidora.system_oficina.purchase.dto;

import com.distribuidora.system_oficina.purchase.enums.Status;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import lombok.Builder;

@Builder
public record PurchaseResponseDTO(
        @Schema(description = "ID da compra")
        Integer id,

        @Schema(description = "ID do fornecedor")
        Integer supplierId,

        @Schema(description = "Nome do fornecedor")
        String supplierName,

        @Schema(description = "ID do funcionário")
        Integer employeeId,

        @Schema(description = "Nome do funcionário")
        String employeeName,

        @Schema(description = "Valor total")
        BigDecimal total,

        @Schema(description = "Status da compra")
        Status status,

        @Schema(description = "Compra ativa", example = "true")
        Boolean active,

        @Schema(description = "Observação")
        String notes,

        @Schema(description = "Data de criação")
        Instant createdAt,

        @Schema(description = "Data de atualização")
        Instant updatedAt,

        @Schema(description = "Itens da compra")
        List<PurchaseItemDTO> items) {
}
