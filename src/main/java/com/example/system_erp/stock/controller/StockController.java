package com.example.system_erp.stock.controller;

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
import org.springframework.web.bind.annotation.RestController;

import com.example.system_erp.stock.dto.StockMovement;
import com.example.system_erp.stock.dto.StockRequest;
import com.example.system_erp.stock.dto.StockResponse;
import com.example.system_erp.stock.service.StockService;

import static org.springframework.http.HttpStatus.CREATED;
import org.springframework.web.bind.annotation.ResponseStatus;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

@RestController
@RequiredArgsConstructor
@RequestMapping("/stock")
@Tag(name = "Stock", description = "Stock and inventory management endpoints")
public class StockController {

    private final StockService stockService;

    @PostMapping
    @ResponseStatus(CREATED)
    @Operation(summary = "Create a stock entry", description = "Creates a stock record for a product")
    public StockResponse create(@Valid @RequestBody StockRequest dto, @AuthenticationPrincipal Jwt jwt) {
        return stockService.create(dto, Integer.valueOf(jwt.getClaimAsString("employee_id")));
    }

    @GetMapping
    @Operation(summary = "List stock", description = "Returns stock records with pagination")
    public Page<StockResponse> list(@PageableDefault(size = 20, sort = "id", direction = ASC) Pageable pageable) {
        return stockService.list(pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get stock by ID", description = "Returns the stock record matching the provided identifier")
    public StockResponse getById(@PathVariable Integer id) {
        return stockService.findById(id);
    }

    @GetMapping("/low")
    @Operation(summary = "List low stock", description = "Returns stock below its minimum threshold with pagination")
    public Page<StockResponse> listLow(@PageableDefault(size = 20, sort = "id", direction = ASC) Pageable pageable) {
        return stockService.listLow(pageable);
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Update stock", description = "Updates stock information for the specified record")
    public StockResponse update(@PathVariable Integer id, @RequestBody @Valid StockRequest dto) {
        return stockService.update(id, dto);
    }

    @GetMapping("/movements")
    @Operation(summary = "List stock movements", description = "Returns stock movement records with pagination")
    public Page<StockMovement> listMovements(@PageableDefault(size = 20, sort = "id", direction = ASC) Pageable pageable) {
        return stockService.listMovements(pageable);
    }

    @GetMapping("/movements/{productId}")
    @Operation(summary = "List movements by product", description = "Returns movement history for a product with pagination")
    public Page<StockMovement> listMovementsByProduct(@PathVariable Long productId,
            @PageableDefault(size = 20, sort = "id", direction = ASC) Pageable pageable) {
        return stockService.listMovementsByProduct(productId, pageable);
    }
}
