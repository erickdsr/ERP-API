package com.distribuidora.system_oficina.client.service;

import com.distribuidora.system_oficina.client.dto.ClientCityFilterOption;
import com.distribuidora.system_oficina.client.dto.ClientDetailsResponse;
import com.distribuidora.system_oficina.client.dto.ClientListResponse;
import com.distribuidora.system_oficina.client.dto.ClientRequest;
import com.distribuidora.system_oficina.client.dto.ClientSummaryResponse;
import com.distribuidora.system_oficina.client.entity.Client;
import com.distribuidora.system_oficina.client.exception.ClientNotFoundException;
import com.distribuidora.system_oficina.client.mapper.ClientMapper;
import com.distribuidora.system_oficina.client.repository.ClientRepository;
import com.distribuidora.system_oficina.client.validator.ClientValidator;
import com.distribuidora.system_oficina.deletion.DeletionReport;
import com.distribuidora.system_oficina.deletion.enums.DeletionResource;
import com.distribuidora.system_oficina.deletion.DeletionResult;
import com.distribuidora.system_oficina.deletion.DeletionService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ClientService {

    private static final String NO_STATES = "__NONE__";

    private final ClientRepository clientRepository;
    private final ClientMapper clientMapper;
    private final ClientValidator clientValidator;
    private final DeletionService deletionService;

    @Transactional(readOnly = true)
    public List<ClientListResponse> list(boolean includeInactive) {
        return (includeInactive ? clientRepository.findAll() : clientRepository.findByStatus(true)).stream()
                .map(clientMapper::toListResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ClientSummaryResponse getSummary() {
        long activeCount = clientRepository.countByStatus(true);
        long inactiveCount = clientRepository.countByStatus(false);
        return new ClientSummaryResponse(activeCount, inactiveCount, activeCount + inactiveCount);
    }

    @Transactional(readOnly = true)
    public List<ClientCityFilterOption> listCityFilterOptions(String states, String statusFilter) {
        List<String> normalizedStates = clientValidator.normalizeStates(states);
        Boolean status = clientValidator.parseStatusFilter(statusFilter);
        boolean statesEmpty = normalizedStates.isEmpty();
        List<String> queryStates = statesEmpty ? List.of(NO_STATES) : normalizedStates;

        return clientRepository.findCityFilterOptions(queryStates, statesEmpty, status).stream()
                .map(clientMapper::toCityFilterOption)
                .toList();
    }

    @Transactional(readOnly = true)
    public ClientDetailsResponse findById(Integer id) {
        return clientMapper.toDetailsResponse(findClient(id));
    }

    @Transactional
    public ClientDetailsResponse create(ClientRequest dto) {
        Client client = clientMapper.toEntity(dto);
        clientValidator.validateUniqueDocument(client);
        return clientMapper.toDetailsResponse(clientRepository.save(client));
    }

    @Transactional
    public ClientDetailsResponse update(Integer id, ClientRequest dto) {
        Client existing = findClient(id);
        Client updated = clientMapper.updatedEntity(existing, dto);
        clientValidator.validateUniqueDocument(updated);
        return clientMapper.toDetailsResponse(clientRepository.save(updated));
    }

    @Transactional
    public DeletionResult delete(Integer id) {
        return deletionService.delete(DeletionResource.CLIENT, id);
    }

    @Transactional(readOnly = true)
    public DeletionReport getDeletionReport(Integer id) {
        return deletionService.report(DeletionResource.CLIENT, id);
    }

    private Client findClient(Integer id) {
        return clientRepository.findById(id).orElseThrow(() -> new ClientNotFoundException(id));
    }
}
