package com.example.system_erp.client.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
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

import com.example.system_erp.client.dto.ClientCityFilterOption;
import com.example.system_erp.client.dto.ClientDetailsResponse;
import com.example.system_erp.client.dto.ClientListResponse;
import com.example.system_erp.client.dto.ClientRequest;
import com.example.system_erp.client.dto.ClientSummaryResponse;
import com.example.system_erp.client.service.ClientService;
import com.example.system_erp.deletion.DeletionReport;
import com.example.system_erp.deletion.DeletionResult;

import static org.springframework.http.HttpStatus.CREATED;
import static org.springframework.http.HttpStatus.OK;

@RestController
@RequiredArgsConstructor
@RequestMapping("/clients")
@Tag(name = "Clients", description = "Client management endpoints")
public class ClientController {

    private final ClientService clientService;

    @GetMapping
    @Operation(summary = "List clients", description = "Returns paginated clients with an optional inactive filter")
    public Page<ClientListResponse> list(@RequestParam(defaultValue = "false") boolean includeInactive,
            @PageableDefault(size = 20, sort = "id", direction = ASC) Pageable pageable) {
        return clientService.list(includeInactive, pageable);
    }

    @GetMapping("/summary")
    @Operation(summary = "Get client summary", description = "Returns client totals grouped by status")
    public ClientSummaryResponse getSummary() {
        return clientService.getSummary();
    }

    @GetMapping("/filter-options/cities")
    @Operation(summary = "List city filter options", description = "Returns distinct cities with registered clients")
    public List<ClientCityFilterOption> listCityFilterOptions(
            @RequestParam(required = false) String states,
            @RequestParam(defaultValue = "all") String status) {
        return clientService.listCityFilterOptions(states, status);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get client by ID", description = "Returns the client matching the provided identifier")
    public ClientDetailsResponse getById(@PathVariable Integer id) {
        return clientService.findById(id);
    }

    @PostMapping
    @ResponseStatus(CREATED)
    @Operation(summary = "Create a client", description = "Creates a client with the provided details")
    public ClientDetailsResponse create(@RequestBody @Valid ClientRequest dto) {
        return clientService.create(dto);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a client", description = "Updates the client for the specified identifier")
    public ClientDetailsResponse update(@PathVariable Integer id, @RequestBody @Valid ClientRequest dto) {
        return clientService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(OK)
    @Operation(summary = "Delete a client", description = "Deletes or deactivates the client based on its dependencies")
    public DeletionResult delete(@PathVariable Integer id) {
        return clientService.delete(id);
    }

    @GetMapping("/{id}/deletion-report")
    @Operation(summary = "Get client deletion report", description = "Returns dependencies affecting client deletion")
    public DeletionReport getDeletionReport(@PathVariable Integer id) {
        return clientService.getDeletionReport(id);
    }
}
