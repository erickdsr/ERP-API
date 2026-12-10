package com.example.system_erp.category.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.system_erp.category.dto.CategoryRequest;
import com.example.system_erp.category.dto.CategoryResponse;
import com.example.system_erp.category.entity.Category;
import com.example.system_erp.category.exception.CategoryNotFoundException;
import com.example.system_erp.category.mapper.CategoryMapper;
import com.example.system_erp.category.repository.CategoryRepository;
import com.example.system_erp.deletion.DeletionReport;
import com.example.system_erp.deletion.DeletionResult;
import com.example.system_erp.deletion.DeletionService;
import com.example.system_erp.deletion.enums.DeletionResource;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;
    private final DeletionService deletionService;

    @Transactional(readOnly = true)
    public List<CategoryResponse> list(boolean includeInactive) {
        return (includeInactive ? categoryRepository.findAll() : categoryRepository.findByStatus(true)).stream()
                .map(categoryMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CategoryResponse findById(Integer id) {
        return categoryMapper.toResponse(findCategory(id));
    }

    @Transactional
    public CategoryResponse create(CategoryRequest dto) {
        return categoryMapper.toResponse(categoryRepository.save(categoryMapper.toEntity(dto)));
    }

    @Transactional
    public CategoryResponse update(Integer id, CategoryRequest dto) {
        Category existing = findCategory(id);
        Category updated = categoryMapper.updatedEntity(existing, dto);
        return categoryMapper.toResponse(categoryRepository.save(updated));
    }

    @Transactional
    public DeletionResult delete(Integer id) {
        return deletionService.delete(DeletionResource.CATEGORY, id);
    }

    @Transactional(readOnly = true)
    public DeletionReport getDeletionReport(Integer id) {
        return deletionService.report(DeletionResource.CATEGORY, id);
    }

    private Category findCategory(Integer id) {
        return categoryRepository.findById(id).orElseThrow(() -> new CategoryNotFoundException(id));
    }
}
