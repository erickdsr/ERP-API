package com.example.system_erp.sale.dto;

import jakarta.validation.constraints.Digits;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;
import lombok.Builder;

@Builder
public record SaleRequest(
        @NotNull @Positive @Schema(description = "ID do cliente", example = "3") Integer clientId,
        @PositiveOrZero @Schema(description = "Desconto geral", example = "20.50")
        @Digits(integer = 17, fraction = 2) BigDecimal discount,
        @Size(max = 255) @Schema(description = "Observações", example = "Venda balcão") String notes,
        @Valid @NotEmpty List<@NotNull SaleItem> items,
        @Valid @NotEmpty List<@NotNull SalePayment> payments) {
}
