package com.example.system_erp.client.service;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.system_erp.client.dto.ClientCityFilterOption;
import com.example.system_erp.client.dto.ClientDetailsResponse;
import com.example.system_erp.client.dto.ClientListResponse;
import com.example.system_erp.client.dto.ClientRequest;
import com.example.system_erp.client.dto.ClientSummaryResponse;
import com.example.system_erp.client.entity.Client;
import com.example.system_erp.client.exception.ClientNotFoundException;
import com.example.system_erp.client.mapper.ClientMapper;
import com.example.system_erp.client.repository.ClientRepository;
import com.example.system_erp.client.validator.ClientValidator;
import com.example.system_erp.deletion.DeletionReport;
import com.example.system_erp.deletion.DeletionResult;
import com.example.system_erp.deletion.DeletionService;
import com.example.system_erp.deletion.enums.DeletionResource;

@Service
@RequiredArgsConstructor
public class ClientService {

    private static final String NO_STATES = "__NONE__";

    private final ClientRepository clientRepository;
    private final ClientMapper clientMapper;
    private final ClientValidator clientValidator;
    private final DeletionService deletionService;

    @Transactional(readOnly = true)
    public Page<ClientListResponse> list(boolean includeInactive, Pageable pageable) {
        return (includeInactive ? clientRepository.findAll(pageable) : clientRepository.findByStatus(true, pageable))
                .map(clientMapper::toListResponse);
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
