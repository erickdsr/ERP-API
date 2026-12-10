package com.example.system_erp.supplier.validator;

import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import com.example.system_erp.supplier.entity.Supplier;
import com.example.system_erp.supplier.exception.DuplicateSupplierCnpjException;
import com.example.system_erp.supplier.repository.SupplierRepository;

@Component
@RequiredArgsConstructor
public class SupplierValidator {

    private final SupplierRepository supplierRepository;

    public void validate(Supplier supplier) {
        supplierRepository.findByCnpj(supplier.getCnpj())
                .filter(existing -> !Objects.equals(existing.getId(), supplier.getId()))
                .ifPresent(existing -> {
                    throw new DuplicateSupplierCnpjException(supplier.getCnpj());
                });
    }
}
