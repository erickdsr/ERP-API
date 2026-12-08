package com.distribuidora.system_oficina.category.mapper;

import com.distribuidora.system_oficina.category.dto.CategoryRequestDTO;
import com.distribuidora.system_oficina.category.dto.CategoryResponseDTO;
import com.distribuidora.system_oficina.category.entity.Category;
import org.springframework.stereotype.Component;

@Component
public class CategoryMapper {

    public Category toEntity(CategoryRequestDTO dto) {
        return new Category(null, trim(dto.name()), trimToNull(dto.description()), activeStatus(dto), null);
    }

    public Category updatedEntity(Category existing, CategoryRequestDTO dto) {
        return new Category(
                existing.getId(),
                trim(dto.name()),
                trimToNull(dto.description()),
                activeStatus(dto),
                existing.getCreatedAt());
    }

    public CategoryResponseDTO toResponse(Category category) {
        return CategoryResponseDTO.builder()
                .id(category.getId())
                .name(category.getName())
                .description(category.getDescription())
                .status(category.getStatus())
                .createdAt(category.getCreatedAt())
                .build();
    }

    private Boolean activeStatus(CategoryRequestDTO dto) {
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
