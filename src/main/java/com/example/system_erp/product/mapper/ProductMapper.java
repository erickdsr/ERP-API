package com.example.system_erp.product.mapper;

import java.time.Instant;
import org.springframework.stereotype.Component;

import com.example.system_erp.category.entity.Category;
import com.example.system_erp.product.dto.ProductRequest;
import com.example.system_erp.product.dto.ProductResponse;
import com.example.system_erp.product.entity.Product;
import com.example.system_erp.supplier.entity.Supplier;

import com.example.system_erp.security.FinancialAccess;

@Component
public class ProductMapper {

    public Product toEntity(ProductRequest dto, Category category, Supplier supplier) {
        return map(null, dto, category, supplier, null, null);
    }

    public Product updatedEntity(
            Product existing,
            ProductRequest dto,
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

    public ProductResponse toResponse(Product product) {
        return ProductResponse.builder()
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
                .costPrice(FinancialAccess.canReadCosts() ? product.getCostPrice() : null)
                .salePrice(product.getSalePrice())
                .unit(product.getUnit())
                .status(product.isActive())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();
    }

    private Product map(
            Long id,
            ProductRequest dto,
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
