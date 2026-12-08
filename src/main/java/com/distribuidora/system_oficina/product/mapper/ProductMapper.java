package com.distribuidora.system_oficina.product.mapper;

import com.distribuidora.system_oficina.category.entity.Category;
import com.distribuidora.system_oficina.product.dto.ProductRequestDTO;
import com.distribuidora.system_oficina.product.dto.ProductResponseDTO;
import com.distribuidora.system_oficina.product.entity.Product;
import com.distribuidora.system_oficina.supplier.entity.Supplier;
import java.time.Instant;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

    public Product toEntity(ProductRequestDTO dto, Category category, Supplier supplier) {
        return map(null, dto, category, supplier, null, null);
    }

    public Product updatedEntity(
            Product existing,
            ProductRequestDTO dto,
            Category category,
            Supplier supplier) {

        return map(
                existing.getId(),
                dto,
                category,
                supplier,
                existing.getCreatedAt(),
                existing.getUpdatedAt());
    }

    public ProductResponseDTO toResponse(Product product) {
        return ProductResponseDTO.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .partNumber(product.getPartNumber())
                .barCode(product.getBarCode())
                .brand(product.getBrand())
                .categoryId(product.getCategory().getId())
                .categoryName(product.getCategory().getName())
                .supplierId(product.getSupplier() == null ? null : product.getSupplier().getId())
                .supplierName(product.getSupplier() == null ? null : product.getSupplier().getName())
                .costPrice(product.getCostPrice())
                .salePrice(product.getSalePrice())
                .unit(product.getUnit())
                .status(product.isActive())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();
    }

    private Product map(
            Long id,
            ProductRequestDTO dto,
            Category category,
            Supplier supplier,
            Instant createdAt,
            Instant updatedAt) {
        return new Product(
                id,
                trim(dto.name()),
                trimToNull(dto.description()),
                trimToNull(dto.barCode()),
                trim(dto.partNumber()),
                trim(dto.brand()),
                supplier,
                category,
                dto.unit(),
                dto.costPrice(),
                dto.salePrice(),
                dto.status(),
                createdAt,
                updatedAt);
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }

    private String trimToNull(String value) {
        String trimmed = trim(value);
        return trimmed == null || trimmed.isEmpty() ? null : trimmed;
    }

}
