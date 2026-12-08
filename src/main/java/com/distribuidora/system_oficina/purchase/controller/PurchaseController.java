package com.distribuidora.system_oficina.purchase.controller;

import com.distribuidora.system_oficina.purchase.dto.PurchaseDeletionResponse;
import com.distribuidora.system_oficina.purchase.dto.PurchaseRequestDTO;
import com.distribuidora.system_oficina.purchase.dto.PurchaseResponseDTO;
import com.distribuidora.system_oficina.purchase.service.PurchaseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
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
import static org.springframework.http.HttpStatus.CREATED;
import static org.springframework.http.HttpStatus.OK;

@RestController
@RequiredArgsConstructor
@RequestMapping("/purchases")
@Tag(name = "Purchases", description = "Purchase management endpoints")
public class PurchaseController {

    private final PurchaseService purchaseService;

    @PostMapping
    @ResponseStatus(CREATED)
    @Operation(summary = "Create a new purchase", description = "Registers a purchase with its items and supplier")
    public PurchaseResponseDTO create(@Valid @RequestBody PurchaseRequestDTO dto) {
        return purchaseService.create(dto);
    }

    @GetMapping
    @Operation(summary = "List purchases", description = "Returns purchases with an optional inactive filter")
    public List<PurchaseResponseDTO> list(@RequestParam(defaultValue = "false") boolean includeInactive) {
        return purchaseService.list(includeInactive);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get purchase by ID", description = "Returns the purchase matching the provided identifier")
    public PurchaseResponseDTO getById(@PathVariable Integer id) {
        return purchaseService.findById(id);
    }

    @PatchMapping("/confirm/{id}")
    @Operation(summary = "Confirm a purchase", description = "Marks the purchase as received and updates stock")
    public PurchaseResponseDTO confirm(@PathVariable Integer id) {
        return purchaseService.confirm(id);
    }

    @PatchMapping("/cancel/{id}")
    @Operation(summary = "Cancel a purchase", description = "Cancels the purchase identified by the provided ID")
    public PurchaseResponseDTO cancel(@PathVariable Integer id) {
        return purchaseService.cancel(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(OK)
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Delete a purchase", description = "Deletes or deactivates a purchase according to its status and dependencies")
    public PurchaseDeletionResponse delete(@PathVariable Integer id) {
        return purchaseService.delete(id);
    }
}
