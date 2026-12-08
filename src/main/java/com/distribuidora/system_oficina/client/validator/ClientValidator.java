package com.distribuidora.system_oficina.client.validator;

import com.distribuidora.system_oficina.client.entity.Client;
import com.distribuidora.system_oficina.client.exception.DuplicateClientDocumentException;
import com.distribuidora.system_oficina.client.repository.ClientRepository;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
@RequiredArgsConstructor
public class ClientValidator {

    private final ClientRepository clientRepository;

    public void validateUniqueDocument(Client client) {
        clientRepository.findByCpfCnpj(client.getCpfCnpj())
                .filter(existing -> !Objects.equals(existing.getId(), client.getId()))
                .ifPresent(existing -> {
                    throw new DuplicateClientDocumentException(client.getCpfCnpj());
                });
    }

    public List<String> normalizeStates(String states) {
        if (!StringUtils.hasText(states)) {
            return List.of();
        }
        return Arrays.stream(states.split(","))
                .filter(StringUtils::hasText)
                .map(state -> state.trim().toUpperCase(Locale.ROOT))
                .distinct()
                .toList();
    }

    public Boolean parseStatusFilter(String statusFilter) {
        return switch (statusFilter == null ? "all" : statusFilter.trim().toLowerCase(Locale.ROOT)) {
            case "active" -> true;
            case "inactive" -> false;
            default -> null;
        };
    }
}
