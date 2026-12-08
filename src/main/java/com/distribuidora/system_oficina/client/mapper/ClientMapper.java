package com.distribuidora.system_oficina.client.mapper;

import com.distribuidora.system_oficina.client.dto.ClientCityFilterOptionDTO;
import com.distribuidora.system_oficina.client.dto.ClientDetailsResponseDTO;
import com.distribuidora.system_oficina.client.dto.ClientListResponseDTO;
import com.distribuidora.system_oficina.client.dto.ClientRequestDTO;
import com.distribuidora.system_oficina.client.entity.Client;
import com.distribuidora.system_oficina.client.repository.ClientRepository;
import java.util.Arrays;
import java.util.Locale;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class ClientMapper {

    public Client toEntity(ClientRequestDTO dto) {
        Client client = new Client();
        client.setName(trim(dto.name()));
        client.setCpfCnpj(digits(dto.cpfCnpj()));
        client.setEmail(trim(dto.email()));
        client.setClientType(trim(dto.clientType()));
        client.setPhone(digits(dto.phone()));
        client.setSecondaryPhone(digits(dto.secondaryPhone()));
        client.setAddress(trim(dto.address()));
        client.setZipCode(digits(dto.zipCode()));
        client.setStreet(trim(dto.street()));
        client.setNumber(trim(dto.number()));
        client.setComplement(trim(dto.complement()));
        client.setDistrict(trim(dto.district()));
        client.setCity(trim(dto.city()));
        client.setState(trim(dto.state()));
        client.setNotes(trim(dto.notes()));
        client.setStatus(dto.status() == null ? true : dto.status());
        return client;
    }

    public Client updatedEntity(Client entity, ClientRequestDTO dto) {
        merge(dto.name(), entity::setName);
        mergeDigits(dto.cpfCnpj(), entity::setCpfCnpj);
        merge(dto.clientType(), entity::setClientType);
        mergeNullable(dto.email(), entity::setEmail);
        mergeDigits(dto.phone(), entity::setPhone);
        mergeDigits(dto.secondaryPhone(), entity::setSecondaryPhone);
        mergeNullable(dto.address(), entity::setAddress);
        mergeDigits(dto.zipCode(), entity::setZipCode);
        mergeNullable(dto.street(), entity::setStreet);
        mergeNullable(dto.number(), entity::setNumber);
        mergeNullable(dto.complement(), entity::setComplement);
        mergeNullable(dto.district(), entity::setDistrict);
        mergeNullable(dto.city(), entity::setCity);
        mergeNullable(dto.state(), entity::setState);
        mergeNullable(dto.notes(), entity::setNotes);
        if (dto.status() != null) {
            entity.setStatus(dto.status());
        }
        return entity;
    }

    public ClientDetailsResponseDTO toDetailsResponse(Client client) {
        return ClientDetailsResponseDTO.builder()
                .id(client.getId())
                .name(client.getName())
                .cpfCnpj(client.getCpfCnpj())
                .clientType(client.getClientType())
                .email(client.getEmail())
                .phone(client.getPhone())
                .secondaryPhone(client.getSecondaryPhone())
                .address(client.getAddress())
                .zipCode(client.getZipCode())
                .street(client.getStreet())
                .number(client.getNumber())
                .complement(client.getComplement())
                .district(client.getDistrict())
                .city(client.getCity())
                .state(client.getState())
                .notes(client.getNotes())
                .status(client.getStatus())
                .createdAt(client.getCreatedAt())
                .updatedAt(client.getUpdatedAt())
                .build();
    }

    public ClientListResponseDTO toListResponse(Client client) {
        return ClientListResponseDTO.builder()
                .id(client.getId())
                .name(client.getName())
                .cpfCnpj(client.getCpfCnpj())
                .clientType(client.getClientType())
                .email(client.getEmail())
                .phone(client.getPhone())
                .city(client.getCity())
                .state(client.getState())
                .status(client.getStatus())
                .createdAt(client.getCreatedAt())
                .updatedAt(client.getUpdatedAt())
                .build();
    }

    public ClientCityFilterOptionDTO toCityFilterOption(ClientRepository.CityFilterOptionProjection option) {
        return new ClientCityFilterOptionDTO(option.getState(), displayCity(option.getCity()), option.getClientCount());
    }

    private void merge(String value, java.util.function.Consumer<String> setter) {
        if (value != null && !value.isBlank()) {
            setter.accept(value.trim());
        }
    }

    private void mergeNullable(String value, java.util.function.Consumer<String> setter) {
        if (value != null) {
            setter.accept(value.trim());
        }
    }

    private void mergeDigits(String value, java.util.function.Consumer<String> setter) {
        if (value != null) {
            setter.accept(digits(value));
        }
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }

    private String digits(String value) {
        return value == null ? null : value.replaceAll("\\D", "");
    }

    private String displayCity(String value) {
        if (value == null || value.isBlank()) {
            return "";
        }
        String[] words = value.trim().toLowerCase(Locale.forLanguageTag("pt-BR")).split("\\s+");
        return Arrays.stream(words)
                .map(word -> word.length() <= 2 ? word : word.substring(0, 1).toUpperCase(Locale.forLanguageTag("pt-BR")) + word.substring(1))
                .collect(Collectors.joining(" "));
    }
}
