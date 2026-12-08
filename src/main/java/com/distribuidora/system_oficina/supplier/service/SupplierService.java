package com.distribuidora.system_oficina.supplier.service;

import com.distribuidora.system_oficina.deletion.DeletionReportDTO;
import com.distribuidora.system_oficina.deletion.enums.DeletionResource;
import com.distribuidora.system_oficina.deletion.DeletionResultDTO;
import com.distribuidora.system_oficina.deletion.DeletionService;
import com.distribuidora.system_oficina.supplier.dto.SupplierRequestDTO;
import com.distribuidora.system_oficina.supplier.dto.SupplierResponseDTO;
import com.distribuidora.system_oficina.supplier.entity.Supplier;
import com.distribuidora.system_oficina.supplier.exception.SupplierNotFoundException;
import com.distribuidora.system_oficina.supplier.mapper.SupplierMapper;
import com.distribuidora.system_oficina.supplier.repository.SupplierRepository;
import com.distribuidora.system_oficina.supplier.validator.SupplierValidator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SupplierService {

    private final SupplierRepository supplierRepository;
    private final SupplierMapper supplierMapper;
    private final SupplierValidator supplierValidator;
    private final DeletionService deletionService;

    @Transactional(readOnly = true)
    public List<SupplierResponseDTO> list(boolean includeInactive) {
        return (includeInactive
                ? supplierRepository.findAllByOrderByNameAsc()
                : supplierRepository.findByStatusOrderByNameAsc(true)).stream()
                .map(supplierMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public SupplierResponseDTO findById(Integer id) {
        return supplierMapper.toResponse(findSupplier(id));
    }

    @Transactional
    public SupplierResponseDTO create(SupplierRequestDTO dto) {
        Supplier supplier = supplierMapper.toEntity(dto);
        supplierValidator.validate(supplier);
        return supplierMapper.toResponse(supplierRepository.save(supplier));
    }

    @Transactional
    public SupplierResponseDTO update(Integer id, SupplierRequestDTO dto) {
        Supplier existing = findSupplier(id);
        Supplier updated = supplierMapper.updatedEntity(existing, dto);
        supplierValidator.validate(updated);
        return supplierMapper.toResponse(supplierRepository.save(updated));
    }

    @Transactional
    public DeletionResultDTO delete(Integer id) {
        return deletionService.delete(DeletionResource.SUPPLIER, id);
    }

    @Transactional(readOnly = true)
    public DeletionReportDTO getDeletionReport(Integer id) {
        return deletionService.report(DeletionResource.SUPPLIER, id);
    }

    private Supplier findSupplier(Integer id) {
        return supplierRepository.findById(id).orElseThrow(() -> new SupplierNotFoundException(id));
    }
}
