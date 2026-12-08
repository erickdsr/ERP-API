package com.distribuidora.system_oficina.sale.dto;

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
public record SaleRequestDTO(
        @NotNull @Positive @Schema(description = "ID do cliente", example = "3") Integer clientId,
        @NotNull @Positive @Schema(description = "ID do funcionário", example = "4") Integer employeeId,
        @PositiveOrZero @Schema(description = "Desconto geral", example = "20.50") BigDecimal discount,
        @Size(max = 255) @Schema(description = "Observações", example = "Venda balcão") String notes,
        @Valid @NotEmpty List<SaleItemDTO> items,
        @Valid @NotEmpty List<SalePaymentDTO> payments) {
}
