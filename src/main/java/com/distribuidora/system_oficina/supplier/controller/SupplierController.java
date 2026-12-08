package com.distribuidora.system_oficina.supplier.controller;

import com.distribuidora.system_oficina.deletion.DeletionReportDTO;
import com.distribuidora.system_oficina.deletion.DeletionResultDTO;
import com.distribuidora.system_oficina.supplier.dto.SupplierRequestDTO;
import com.distribuidora.system_oficina.supplier.dto.SupplierResponseDTO;
import com.distribuidora.system_oficina.supplier.service.SupplierService;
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
@RequestMapping("/suppliers")
@Tag(name = "Suppliers", description = "Supplier management endpoints")
public class SupplierController {

    private final SupplierService supplierService;

    @GetMapping
    @Operation(summary = "List suppliers", description = "Returns suppliers with an optional inactive filter")
    public List<SupplierResponseDTO> list(@RequestParam(defaultValue = "false") boolean includeInactive) {
        return supplierService.list(includeInactive);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get supplier by ID", description = "Returns the supplier matching the provided identifier")
    public SupplierResponseDTO getById(@PathVariable Integer id) {
        return supplierService.findById(id);
    }

    @PostMapping
    @ResponseStatus(CREATED)
    @Operation(summary = "Create a supplier", description = "Creates a supplier record with the provided details")
    public SupplierResponseDTO create(@RequestBody @Valid SupplierRequestDTO dto) {
        return supplierService.create(dto);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a supplier", description = "Updates the supplier for the specified identifier")
    public SupplierResponseDTO update(@PathVariable Integer id, @RequestBody @Valid SupplierRequestDTO dto) {
        return supplierService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(OK)
    @Operation(summary = "Delete a supplier", description = "Deletes or deactivates a supplier based on its dependencies")
    public DeletionResultDTO delete(@PathVariable Integer id) {
        return supplierService.delete(id);
    }

    @GetMapping("/{id}/deletion-report")
    @Operation(summary = "Get supplier deletion report", description = "Returns dependencies affecting supplier deletion")
    public DeletionReportDTO getDeletionReport(@PathVariable Integer id) {
        return supplierService.getDeletionReport(id);
    }
}
