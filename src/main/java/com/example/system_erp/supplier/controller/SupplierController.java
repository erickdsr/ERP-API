package com.example.system_erp.supplier.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import static org.springframework.data.domain.Sort.Direction.ASC;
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

import com.example.system_erp.deletion.DeletionReport;
import com.example.system_erp.deletion.DeletionResult;
import com.example.system_erp.supplier.dto.SupplierRequest;
import com.example.system_erp.supplier.dto.SupplierResponse;
import com.example.system_erp.supplier.service.SupplierService;

import static org.springframework.http.HttpStatus.CREATED;
import static org.springframework.http.HttpStatus.OK;

@RestController
@RequiredArgsConstructor
@RequestMapping("/suppliers")
@Tag(name = "Suppliers", description = "Supplier management endpoints")
public class SupplierController {

    private final SupplierService supplierService;

    @GetMapping
    @Operation(summary = "List suppliers", description = "Returns paginated suppliers with an optional inactive filter")
    public Page<SupplierResponse> list(@RequestParam(defaultValue = "false") boolean includeInactive,
            @PageableDefault(size = 20, sort = {"name", "id"}, direction = ASC) Pageable pageable) {
        return supplierService.list(includeInactive, pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get supplier by ID", description = "Returns the supplier matching the provided identifier")
    public SupplierResponse getById(@PathVariable Integer id) {
        return supplierService.findById(id);
    }

    @PostMapping
    @ResponseStatus(CREATED)
    @Operation(summary = "Create a supplier", description = "Creates a supplier record with the provided details")
    public SupplierResponse create(@RequestBody @Valid SupplierRequest dto) {
        return supplierService.create(dto);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a supplier", description = "Updates the supplier for the specified identifier")
    public SupplierResponse update(@PathVariable Integer id, @RequestBody @Valid SupplierRequest dto) {
        return supplierService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(OK)
    @Operation(summary = "Delete a supplier", description = "Deletes or deactivates a supplier based on its dependencies")
    public DeletionResult delete(@PathVariable Integer id) {
        return supplierService.delete(id);
    }

    @GetMapping("/{id}/deletion-report")
    @Operation(summary = "Get supplier deletion report", description = "Returns dependencies affecting supplier deletion")
    public DeletionReport getDeletionReport(@PathVariable Integer id) {
        return supplierService.getDeletionReport(id);
    }
}
