package com.distribuidora.system_oficina.client.service;

import com.distribuidora.system_oficina.client.dto.ClientCityFilterOptionDTO;
import com.distribuidora.system_oficina.client.dto.ClientDetailsResponseDTO;
import com.distribuidora.system_oficina.client.dto.ClientListResponseDTO;
import com.distribuidora.system_oficina.client.dto.ClientRequestDTO;
import com.distribuidora.system_oficina.client.dto.ClientSummaryResponseDTO;
import com.distribuidora.system_oficina.client.entity.Client;
import com.distribuidora.system_oficina.client.exception.ClientNotFoundException;
import com.distribuidora.system_oficina.client.mapper.ClientMapper;
import com.distribuidora.system_oficina.client.repository.ClientRepository;
import com.distribuidora.system_oficina.client.validator.ClientValidator;
import com.distribuidora.system_oficina.deletion.DeletionReportDTO;
import com.distribuidora.system_oficina.deletion.enums.DeletionResource;
import com.distribuidora.system_oficina.deletion.DeletionResultDTO;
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
    public List<ClientListResponseDTO> list(boolean includeInactive) {
        return (includeInactive ? clientRepository.findAll() : clientRepository.findByStatus(true)).stream()
                .map(clientMapper::toListResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ClientSummaryResponseDTO getSummary() {
        long activeCount = clientRepository.countByStatus(true);
        long inactiveCount = clientRepository.countByStatus(false);
        return new ClientSummaryResponseDTO(activeCount, inactiveCount, activeCount + inactiveCount);
    }

    @Transactional(readOnly = true)
    public List<ClientCityFilterOptionDTO> listCityFilterOptions(String states, String statusFilter) {
        List<String> normalizedStates = clientValidator.normalizeStates(states);
        Boolean status = clientValidator.parseStatusFilter(statusFilter);
        boolean statesEmpty = normalizedStates.isEmpty();
        List<String> queryStates = statesEmpty ? List.of(NO_STATES) : normalizedStates;

        return clientRepository.findCityFilterOptions(queryStates, statesEmpty, status).stream()
                .map(clientMapper::toCityFilterOption)
                .toList();
    }

    @Transactional(readOnly = true)
    public ClientDetailsResponseDTO findById(Integer id) {
        return clientMapper.toDetailsResponse(findClient(id));
    }

    @Transactional
    public ClientDetailsResponseDTO create(ClientRequestDTO dto) {
        Client client = clientMapper.toEntity(dto);
        clientValidator.validateUniqueDocument(client);
        return clientMapper.toDetailsResponse(clientRepository.save(client));
    }

    @Transactional
    public ClientDetailsResponseDTO update(Integer id, ClientRequestDTO dto) {
        Client existing = findClient(id);
        Client updated = clientMapper.updatedEntity(existing, dto);
        clientValidator.validateUniqueDocument(updated);
        return clientMapper.toDetailsResponse(clientRepository.save(updated));
    }

    @Transactional
    public DeletionResultDTO delete(Integer id) {
        return deletionService.delete(DeletionResource.CLIENT, id);
    }

    @Transactional(readOnly = true)
    public DeletionReportDTO getDeletionReport(Integer id) {
        return deletionService.report(DeletionResource.CLIENT, id);
    }

    private Client findClient(Integer id) {
        return clientRepository.findById(id).orElseThrow(() -> new ClientNotFoundException(id));
    }
}
