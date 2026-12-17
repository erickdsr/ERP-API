package com.example.system_erp.product.dto;

import jakarta.validation.constraints.Digits;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

import com.example.system_erp.product.enums.Unit;

import lombok.Builder;

@Builder(toBuilder = true)
public record ProductRequest(
        @NotBlank
        @Size(max = 150)
        @Schema(description = "Nome do produto", example = "Óleo")
        String name,

        @Size(max = 255)
        @Schema(description = "Descrição do produto", example = "Óleo 5w40")
        String description,

        @NotBlank(message = "O numero da peca e obrigatorio")
        @Size(max = 50)
        @Schema(description = "Número da peça informado pelo fabricante", example = "BOS-0986AB1234")
        String partNumber,

        @Size(max = 14)
        @Pattern(regexp = "^$|\\d+", message = "O codigo de barras deve conter apenas numeros")
        @Schema(description = "Código de barras EAN numérico do produto", example = "7891234567890")
        String barCode,

        @NotBlank(message = "A marca e obrigatoria")
        @Size(max = 80)
        @Schema(description = "Marca/fabricante do produto", example = "Marca Exemplo")
        String brand,

        @NotNull(message = "A categoria é obrigatória")
        @Positive
        @Schema(description = "ID da categoria", example = "1")
        Integer categoryId,

        @NotNull(message = "O fornecedor e obrigatorio")
        @Positive
        @Schema(description = "ID do fornecedor principal", example = "2")
        Integer supplierId,

        @PositiveOrZero(message = "O preco de custo nao pode ser negativo")
        @Schema(description = "Somente MANAGER. Obrigatorio no POST. Omitir ou enviar null no PUT preserva o custo.", example = "10.00")
        @Digits(integer = 17, fraction = 2) BigDecimal costPrice,

        @NotNull(message = "O preco de venda e obrigatorio")
        @PositiveOrZero(message = "O preco de venda nao pode ser negativo")
        @Schema(description = "Preço de venda", example = "15.00")
        @Digits(integer = 17, fraction = 2) BigDecimal salePrice,

        @NotNull(message = "A unidade e obrigatoria")
        @Schema(description = "Unidade de medida", example = "UN")
        Unit unit,

        @Schema(description = "Confirma venda abaixo do custo", example = "false")
        Boolean allowSaleBelowCost,

        @Schema(description = "Status do produto", example = "true")
        boolean status) {
}
