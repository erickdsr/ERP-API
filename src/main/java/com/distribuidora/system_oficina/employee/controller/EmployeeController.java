package com.distribuidora.system_oficina.employee.controller;

import com.distribuidora.system_oficina.deletion.DeletionReportDTO;
import com.distribuidora.system_oficina.deletion.DeletionResultDTO;
import com.distribuidora.system_oficina.employee.dto.EmployeeRequestDTO;
import com.distribuidora.system_oficina.employee.dto.EmployeeResponseDTO;
import com.distribuidora.system_oficina.employee.service.EmployeeService;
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
@RequestMapping("/employees")
@Tag(name = "Employees", description = "Employee management endpoints")
public class EmployeeController {

    private final EmployeeService employeeService;

    @GetMapping
    @Operation(summary = "List employees", description = "Returns employees with an optional inactive filter")
    public List<EmployeeResponseDTO> list(@RequestParam(defaultValue = "false") boolean includeInactive) {
        return employeeService.list(includeInactive);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get employee by ID", description = "Returns the employee matching the provided identifier")
    public EmployeeResponseDTO getById(@PathVariable Integer id) {
        return employeeService.findById(id);
    }

    @PostMapping
    @ResponseStatus(CREATED)
    @Operation(summary = "Create an employee", description = "Creates an employee account with the provided information")
    public EmployeeResponseDTO create(@RequestBody @Valid EmployeeRequestDTO dto) {
        return employeeService.create(dto);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an employee", description = "Updates the employee for the specified identifier")
    public EmployeeResponseDTO update(@PathVariable Integer id, @RequestBody @Valid EmployeeRequestDTO dto) {
        return employeeService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(OK)
    @Operation(summary = "Delete an employee", description = "Deletes or deactivates the employee based on its dependencies")
    public DeletionResultDTO delete(@PathVariable Integer id) {
        return employeeService.delete(id);
    }

    @GetMapping("/{id}/deletion-report")
    @Operation(summary = "Get employee deletion report", description = "Returns dependencies affecting employee deletion")
    public DeletionReportDTO getDeletionReport(@PathVariable Integer id) {
        return employeeService.getDeletionReport(id);
    }
}
