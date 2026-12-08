package com.distribuidora.system_oficina.supplier.mapper;

import com.distribuidora.system_oficina.supplier.dto.SupplierRequestDTO;
import com.distribuidora.system_oficina.supplier.dto.SupplierResponseDTO;
import com.distribuidora.system_oficina.supplier.entity.Supplier;
import java.time.Instant;
import org.springframework.stereotype.Component;

@Component
public class SupplierMapper {

    public Supplier toEntity(SupplierRequestDTO dto) {
        return map(null, dto, null, null);
    }

    public Supplier updatedEntity(Supplier existing, SupplierRequestDTO dto) {
        return map(existing.getId(), dto, existing.getCreatedAt(), existing.getUpdatedAt());
    }

    public SupplierResponseDTO toResponse(Supplier supplier) {
        return SupplierResponseDTO.builder()
                .id(supplier.getId())
                .name(supplier.getName())
                .legalName(supplier.getLegalName())
                .tradeName(supplier.getTradeName())
                .cnpj(supplier.getCnpj())
                .stateRegistration(supplier.getStateRegistration())
                .contactName(supplier.getContactName())
                .email(supplier.getEmail())
                .phone(supplier.getPhone())
                .address(supplier.getAddress())
                .zipCode(supplier.getZipCode())
                .street(supplier.getStreet())
                .number(supplier.getNumber())
                .district(supplier.getDistrict())
                .complement(supplier.getComplement())
                .city(supplier.getCity())
                .state(supplier.getState())
                .status(supplier.getStatus())
                .createdAt(supplier.getCreatedAt())
                .updatedAt(supplier.getUpdatedAt())
                .build();
    }

    private Supplier map(Integer id, SupplierRequestDTO dto, Instant createdAt, Instant updatedAt) {
        String tradeName = clean(dto.tradeName());
        String displayName = clean(dto.name());
        String street = clean(dto.street());
        String number = clean(dto.number());
        String district = clean(dto.district());
        String address = clean(dto.address());
        if (address == null) {
            address = "%s, %s - %s".formatted(street, number, district);
        }

        return new Supplier(
                id,
                displayName == null ? tradeName : displayName,
                clean(dto.legalName()),
                tradeName,
                onlyDigits(dto.cnpj()),
                clean(dto.stateRegistration()),
                clean(dto.contactName()),
                clean(dto.email()),
                onlyDigits(dto.phone()),
                address,
                onlyDigits(dto.zipCode()),
                street,
                number,
                district,
                clean(dto.complement()),
                clean(dto.city()),
                uppercase(clean(dto.state())),
                dto.status() == null ? true : dto.status(),
                createdAt,
                updatedAt);
    }

    private String onlyDigits(String value) {
        return value == null ? null : value.replaceAll("\\D", "");
    }

    private String clean(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private String uppercase(String value) {
        return value == null ? null : value.toUpperCase();
    }
}
