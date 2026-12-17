package com.example.system_erp.purchase.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import static org.springframework.data.domain.Sort.Direction.ASC;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.system_erp.purchase.dto.PurchaseDeletionResponse;
import com.example.system_erp.purchase.dto.PurchaseRequest;
import com.example.system_erp.purchase.dto.PurchaseResponse;
import com.example.system_erp.purchase.service.PurchaseService;

import static org.springframework.http.HttpStatus.CREATED;
import static org.springframework.http.HttpStatus.OK;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

@RestController
@RequiredArgsConstructor
@RequestMapping("/purchases")
@Tag(name = "Purchases", description = "Purchase management endpoints")
public class PurchaseController {

    private final PurchaseService purchaseService;

    @PostMapping
    @ResponseStatus(CREATED)
    @Operation(summary = "Create a new purchase", description = "Registers a purchase with its items and supplier")
    public PurchaseResponse create(@Valid @RequestBody PurchaseRequest dto, @AuthenticationPrincipal Jwt jwt) {
        return purchaseService.create(dto, Integer.valueOf(jwt.getClaimAsString("employee_id")));
    }

    @GetMapping
    @Operation(summary = "List purchases", description = "Returns paginated purchases with an optional inactive filter")
    public Page<PurchaseResponse> list(@RequestParam(defaultValue = "false") boolean includeInactive,
            @PageableDefault(size = 20, sort = "id", direction = ASC) Pageable pageable) {
        return purchaseService.list(includeInactive, pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get purchase by ID", description = "Returns the purchase matching the provided identifier")
    public PurchaseResponse getById(@PathVariable Integer id) {
        return purchaseService.findById(id);
    }

    @PatchMapping("/confirm/{id}")
    @Operation(summary = "Confirm a purchase", description = "Marks the purchase as received and updates stock")
    public PurchaseResponse confirm(@PathVariable Integer id, @AuthenticationPrincipal Jwt jwt) {
        return purchaseService.confirm(id, Integer.valueOf(jwt.getClaimAsString("employee_id")));
    }

    @PatchMapping("/cancel/{id}")
    @Operation(summary = "Cancel a purchase", description = "Cancels the purchase identified by the provided ID")
    public PurchaseResponse cancel(@PathVariable Integer id) {
        return purchaseService.cancel(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(OK)
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(summary = "Delete a purchase", description = "Deletes or deactivates a purchase according to its status and dependencies")
    public PurchaseDeletionResponse delete(@PathVariable Integer id) {
        return purchaseService.delete(id);
    }
}
