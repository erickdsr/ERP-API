package com.distribuidora.system_oficina.supplier.validator;

import com.distribuidora.system_oficina.supplier.entity.Supplier;
import com.distribuidora.system_oficina.supplier.exception.DuplicateSupplierCnpjException;
import com.distribuidora.system_oficina.supplier.repository.SupplierRepository;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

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
