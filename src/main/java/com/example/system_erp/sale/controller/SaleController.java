package com.example.system_erp.sale.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import static org.springframework.data.domain.Sort.Direction.ASC;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.system_erp.sale.dto.SaleRequest;
import com.example.system_erp.sale.dto.SaleResponse;
import com.example.system_erp.sale.service.SaleService;

import static org.springframework.http.HttpStatus.CREATED;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

@RestController
@RequiredArgsConstructor
@RequestMapping("/sales")
@Tag(name = "Sales", description = "Sales management endpoints")
public class SaleController {

    private final SaleService saleService;

    @PostMapping
    @ResponseStatus(CREATED)
    @Operation(summary = "Create sale", description = "Registers a sale with its items and payments")
    public SaleResponse create(@Valid @RequestBody SaleRequest dto, @AuthenticationPrincipal Jwt jwt) {
        return saleService.create(dto, Integer.valueOf(jwt.getClaimAsString("employee_id")));
    }

    @GetMapping
    @Operation(summary = "List sales", description = "Returns registered sales with pagination")
    public Page<SaleResponse> list(@PageableDefault(size = 20, sort = "id", direction = ASC) Pageable pageable) {
        return saleService.list(pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get sale", description = "Returns the sale matching the provided identifier")
    public SaleResponse findById(@PathVariable Integer id) {
        return saleService.findById(id);
    }

    @PatchMapping("/finalize/{id}")
    @Operation(summary = "Finalize sale", description = "Finalizes the sale identified by the provided ID")
    public SaleResponse finalize(@PathVariable Integer id, @AuthenticationPrincipal Jwt jwt) {
        return saleService.finalize(id, Integer.valueOf(jwt.getClaimAsString("employee_id")));
    }

    @PatchMapping("/cancel/{id}")
    @Operation(summary = "Cancel sale", description = "Cancels the sale identified by the provided ID")
    public SaleResponse cancel(@PathVariable Integer id) {
        return saleService.cancel(id);
    }
}
