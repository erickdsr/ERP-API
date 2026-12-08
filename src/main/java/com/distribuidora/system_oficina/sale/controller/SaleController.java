package com.distribuidora.system_oficina.sale.controller;

import com.distribuidora.system_oficina.sale.dto.SaleRequestDTO;
import com.distribuidora.system_oficina.sale.dto.SaleResponseDTO;
import com.distribuidora.system_oficina.sale.service.SaleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import static org.springframework.http.HttpStatus.CREATED;

@RestController
@RequiredArgsConstructor
@RequestMapping("/sales")
@Tag(name = "Sales", description = "Sales management endpoints")
public class SaleController {

    private final SaleService saleService;

    @PostMapping
    @ResponseStatus(CREATED)
    @Operation(summary = "Create sale", description = "Registers a sale with its items and payments")
    public SaleResponseDTO create(@Valid @RequestBody SaleRequestDTO dto) {
        return saleService.create(dto);
    }

    @GetMapping
    @Operation(summary = "List sales", description = "Returns all registered sales")
    public List<SaleResponseDTO> list() {
        return saleService.list();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get sale", description = "Returns the sale matching the provided identifier")
    public SaleResponseDTO findById(@PathVariable Integer id) {
        return saleService.findById(id);
    }

    @PatchMapping("/finalize/{id}")
    @Operation(summary = "Finalize sale", description = "Finalizes the sale identified by the provided ID")
    public SaleResponseDTO finalize(@PathVariable Integer id) {
        return saleService.finalize(id);
    }

    @PatchMapping("/cancel/{id}")
    @Operation(summary = "Cancel sale", description = "Cancels the sale identified by the provided ID")
    public SaleResponseDTO cancel(@PathVariable Integer id) {
        return saleService.cancel(id);
    }
}
