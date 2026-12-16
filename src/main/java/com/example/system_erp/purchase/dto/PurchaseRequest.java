package com.example.system_erp.purchase.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.List;
import lombok.Builder;

@Builder
public record PurchaseRequest(
        @NotNull
        @Positive
        @Schema(description = "ID do fornecedor", example = "1")
        Integer supplierId,

        @Size(max = 255)
        @Schema(description = "Observação", example = "Compra mensal")
        String notes,

        @Valid
        @NotEmpty
        @Schema(description = "Itens da compra")
        List<@NotNull PurchaseItem> items) {
}
