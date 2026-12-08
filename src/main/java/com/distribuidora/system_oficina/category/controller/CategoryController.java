package com.distribuidora.system_oficina.category.controller;

import com.distribuidora.system_oficina.category.dto.CategoryRequestDTO;
import com.distribuidora.system_oficina.category.dto.CategoryResponseDTO;
import com.distribuidora.system_oficina.category.service.CategoryService;
import com.distribuidora.system_oficina.deletion.DeletionReportDTO;
import com.distribuidora.system_oficina.deletion.DeletionResultDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import static org.springframework.http.HttpStatus.CREATED;
import static org.springframework.http.HttpStatus.OK;

@RestController
@RequiredArgsConstructor
@RequestMapping("/categories")
@Tag(name = "Categories", description = "Category management endpoints")
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping
    @Operation(summary = "List categories", description = "Returns categories with an optional inactive filter")
    public List<CategoryResponseDTO> list(@RequestParam(defaultValue = "false") boolean includeInactive) {
        return categoryService.list(includeInactive);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get category by ID", description = "Returns the category matching the provided identifier")
    public CategoryResponseDTO getById(@PathVariable Integer id) {
        return categoryService.findById(id);
    }

    @PostMapping
    @ResponseStatus(CREATED)
    @Operation(summary = "Create a category", description = "Creates a category with the supplied details")
    public CategoryResponseDTO create(@RequestBody @Valid CategoryRequestDTO dto) {
        return categoryService.create(dto);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a category", description = "Updates the category for the specified identifier")
    public CategoryResponseDTO update(@PathVariable Integer id, @RequestBody @Valid CategoryRequestDTO dto) {
        return categoryService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(OK)
    @Operation(summary = "Delete a category", description = "Deletes or deactivates the category based on its dependencies")
    public DeletionResultDTO delete(@PathVariable Integer id) {
        return categoryService.delete(id);
    }

    @GetMapping("/{id}/deletion-report")
    @Operation(summary = "Get category deletion report", description = "Returns dependencies affecting category deletion")
    public DeletionReportDTO getDeletionReport(@PathVariable Integer id) {
        return categoryService.getDeletionReport(id);
    }
}
