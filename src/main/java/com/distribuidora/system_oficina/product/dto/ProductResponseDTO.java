package com.distribuidora.system_oficina.product.dto;

import com.distribuidora.system_oficina.product.enums.Unit;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.Builder;

@Builder
public record ProductResponseDTO(
        @Schema(description = "ID do produto")
        Long id,

        @Schema(description = "Nome do produto")
        String name,

        @Schema(description = "Descrição do produto")
        String description,

        @Schema(description = "Número da peça")
        String partNumber,

        @Schema(description = "Código de barras")
        String barCode,

        @Schema(description = "Marca/fabricante do produto")
        String brand,

        @Schema(description = "ID da categoria")
        Integer categoryId,

        @Schema(description = "Nome da categoria")
        String categoryName,

        @Schema(description = "ID do fornecedor")
        Integer supplierId,

        @Schema(description = "Nome do fornecedor")
        String supplierName,

        @Schema(description = "Preço de custo")
        BigDecimal costPrice,

        @Schema(description = "Preço de venda")
        BigDecimal salePrice,

        @Schema(description = "Unidade de medida")
        Unit unit,

        @Schema(description = "Status do produto")
        boolean status,

        @Schema(description = "Data de criação do produto")
        Instant createdAt,

        @Schema(description = "Data de atualização do produto")
        Instant updatedAt) {
}
