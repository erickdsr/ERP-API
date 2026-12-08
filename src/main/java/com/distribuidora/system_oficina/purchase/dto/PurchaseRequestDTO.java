package com.distribuidora.system_oficina.purchase.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.List;
import lombok.Builder;

@Builder
public record PurchaseRequestDTO(
        @NotNull
        @Positive
        @Schema(description = "ID do fornecedor", example = "1")
        Integer supplierId,

        @NotNull
        @Positive
        @Schema(description = "ID do funcionário que registra a compra", example = "4")
        Integer employeeId,

        @Size(max = 255)
        @Schema(description = "Observação", example = "Compra mensal")
        String notes,

        @Valid
        @NotEmpty
        @Schema(description = "Itens da compra")
        List<PurchaseItemDTO> items) {
}
