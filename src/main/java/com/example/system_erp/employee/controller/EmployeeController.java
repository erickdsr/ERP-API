package com.example.system_erp.employee.controller;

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
import com.example.system_erp.employee.dto.EmployeeRequest;
import com.example.system_erp.employee.dto.EmployeeResponse;
import com.example.system_erp.employee.service.EmployeeService;

import static org.springframework.http.HttpStatus.CREATED;
import static org.springframework.http.HttpStatus.OK;

@RestController
@RequiredArgsConstructor
@RequestMapping("/employees")
@Tag(name = "Employees", description = "Employee management endpoints")
public class EmployeeController {

    private final EmployeeService employeeService;

    @GetMapping
    @Operation(summary = "List employees", description = "Returns paginated employees with an optional inactive filter")
    public Page<EmployeeResponse> list(@RequestParam(defaultValue = "false") boolean includeInactive,
            @PageableDefault(size = 20, sort = "id", direction = ASC) Pageable pageable) {
        return employeeService.list(includeInactive, pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get employee by ID", description = "Returns the employee matching the provided identifier")
    public EmployeeResponse getById(@PathVariable Integer id) {
        return employeeService.findById(id);
    }

    @PostMapping
    @ResponseStatus(CREATED)
    @Operation(summary = "Create an employee", description = "Creates an employee account with the provided information")
    public EmployeeResponse create(@RequestBody @Valid EmployeeRequest dto) {
        return employeeService.create(dto);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an employee", description = "Updates the employee for the specified identifier")
    public EmployeeResponse update(@PathVariable Integer id, @RequestBody @Valid EmployeeRequest dto) {
        return employeeService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(OK)
    @Operation(summary = "Delete an employee", description = "Deletes or deactivates the employee based on its dependencies")
    public DeletionResult delete(@PathVariable Integer id) {
        return employeeService.delete(id);
    }

    @GetMapping("/{id}/deletion-report")
    @Operation(summary = "Get employee deletion report", description = "Returns dependencies affecting employee deletion")
    public DeletionReport getDeletionReport(@PathVariable Integer id) {
        return employeeService.getDeletionReport(id);
    }
}
