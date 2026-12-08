package com.distribuidora.system_oficina.product.validator;

import com.distribuidora.system_oficina.product.dto.ProductRequestDTO;
import com.distribuidora.system_oficina.product.entity.Product;
import com.distribuidora.system_oficina.product.exception.DuplicateProductValueException;
import com.distribuidora.system_oficina.product.exception.ProductBusinessRuleException;
import com.distribuidora.system_oficina.product.repository.ProductRepository;
import java.math.BigDecimal;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ProductValidator {

    private final ProductRepository productRepository;

    public void validate(ProductRequestDTO dto, Long currentProductId) {
        validatePriceRelationship(dto);
        validateUniquePartNumber(dto.partNumber(), currentProductId);
        validateUniqueBarCode(dto.barCode(), currentProductId);
    }

    private void validatePriceRelationship(ProductRequestDTO dto) {
        BigDecimal costPrice = dto.costPrice();
        BigDecimal salePrice = dto.salePrice();

        if (salePrice.compareTo(costPrice) < 0 && !Boolean.TRUE.equals(dto.allowSaleBelowCost())) {
            throw new ProductBusinessRuleException(
                    "O preco de venda esta abaixo do custo. Confirme a autorizacao para salvar.");
        }
    }

    private void validateUniquePartNumber(String partNumber, Long currentProductId) {
        productRepository.findByPartNumberIgnoreCase(trim(partNumber))
                .filter(product -> belongsToAnotherProduct(product, currentProductId))
                .ifPresent(product -> {
                    throw new DuplicateProductValueException("Numero da peca ja cadastrado.");
                });
    }

    private void validateUniqueBarCode(String barCode, Long currentProductId) {
        String normalizedBarCode = trimToNull(barCode);
        if (normalizedBarCode == null) {
            return;
        }

        productRepository.findByBarCode(normalizedBarCode)
                .filter(product -> belongsToAnotherProduct(product, currentProductId))
                .ifPresent(product -> {
                    throw new DuplicateProductValueException("Codigo de barras ja cadastrado.");
                });
    }

    private boolean belongsToAnotherProduct(Product product, Long currentProductId) {
        return currentProductId == null || !Objects.equals(product.getId(), currentProductId);
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }

    private String trimToNull(String value) {
        String trimmed = trim(value);
        return trimmed == null || trimmed.isEmpty() ? null : trimmed;
    }
}
