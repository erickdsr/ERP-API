package com.example.system_erp.category.mapper;

import org.springframework.stereotype.Component;

import com.example.system_erp.category.dto.CategoryRequest;
import com.example.system_erp.category.dto.CategoryResponse;
import com.example.system_erp.category.entity.Category;

@Component
public class CategoryMapper {

    public Category toEntity(CategoryRequest dto) {
        return new Category(null, trim(dto.name()), trimToNull(dto.description()), activeStatus(dto), null);
    }

    public Category updatedEntity(Category existing, CategoryRequest dto) {
        return new Category(
                existing.getId(),
                trim(dto.name()),
                trimToNull(dto.description()),
                activeStatus(dto),
                existing.getCreatedAt());
    }

    public CategoryResponse toResponse(Category category) {
        return CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .description(category.getDescription())
                .status(category.getStatus())
                .createdAt(category.getCreatedAt())
                .build();
    }

    private Boolean activeStatus(CategoryRequest dto) {
        return dto.status() == null ? true : dto.status();
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }

    private String trimToNull(String value) {
        String trimmed = trim(value);
        return trimmed == null || trimmed.isEmpty() ? null : trimmed;
    }
}
