package com.example.system_erp.supplier.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.system_erp.deletion.DeletionReport;
import com.example.system_erp.deletion.DeletionResult;
import com.example.system_erp.deletion.DeletionService;
import com.example.system_erp.deletion.enums.DeletionResource;
import com.example.system_erp.supplier.dto.SupplierRequest;
import com.example.system_erp.supplier.dto.SupplierResponse;
import com.example.system_erp.supplier.entity.Supplier;
import com.example.system_erp.supplier.exception.SupplierNotFoundException;
import com.example.system_erp.supplier.mapper.SupplierMapper;
import com.example.system_erp.supplier.repository.SupplierRepository;
import com.example.system_erp.supplier.validator.SupplierValidator;

@Service
@RequiredArgsConstructor
public class SupplierService {

    private final SupplierRepository supplierRepository;
    private final SupplierMapper supplierMapper;
    private final SupplierValidator supplierValidator;
    private final DeletionService deletionService;

    @Transactional(readOnly = true)
    public Page<SupplierResponse> list(boolean includeInactive, Pageable pageable) {
        return (includeInactive ? supplierRepository.findAll(pageable) : supplierRepository.findByStatus(true, pageable))
                .map(supplierMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public SupplierResponse findById(Integer id) {
        return supplierMapper.toResponse(findSupplier(id));
    }

    @Transactional
    public SupplierResponse create(SupplierRequest dto) {
        Supplier supplier = supplierMapper.toEntity(dto);
        supplierValidator.validate(supplier);
        return supplierMapper.toResponse(supplierRepository.save(supplier));
    }

    @Transactional
    public SupplierResponse update(Integer id, SupplierRequest dto) {
        Supplier existing = findSupplier(id);
        Supplier updated = supplierMapper.updatedEntity(existing, dto);
        supplierValidator.validate(updated);
        return supplierMapper.toResponse(supplierRepository.save(updated));
    }

    @Transactional
    public DeletionResult delete(Integer id) {
        return deletionService.delete(DeletionResource.SUPPLIER, id);
    }

    @Transactional(readOnly = true)
    public DeletionReport getDeletionReport(Integer id) {
        return deletionService.report(DeletionResource.SUPPLIER, id);
    }

    private Supplier findSupplier(Integer id) {
        return supplierRepository.findById(id).orElseThrow(() -> new SupplierNotFoundException(id));
    }
}
