package com.example.system_erp.supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import com.example.system_erp.deletion.DeletionService;
import com.example.system_erp.deletion.enums.DeletionResource;
import com.example.system_erp.supplier.dto.SupplierRequest;
import com.example.system_erp.supplier.dto.SupplierResponse;
import com.example.system_erp.supplier.entity.Supplier;
import com.example.system_erp.supplier.mapper.SupplierMapper;
import com.example.system_erp.supplier.repository.SupplierRepository;
import com.example.system_erp.supplier.service.SupplierService;
import com.example.system_erp.supplier.validator.SupplierValidator;

@ExtendWith(MockitoExtension.class)
class SupplierServiceTest {

    @Mock
    private SupplierRepository supplierRepository;

    @Mock
    private DeletionService deletionService;

    @Spy
    private SupplierMapper supplierMapper;

    @Mock
    private SupplierValidator supplierValidator;

    @InjectMocks
    private SupplierService supplierService;

    @Test
    @DisplayName("createSupplier com dados validos deve criar o fornecedor corretamente")
    void createSupplier_dadosValidos_deveCriarFornecedorCorretamente() {
        SupplierRequest request = validRequest().build();

        Supplier savedSupplier = new Supplier();
        savedSupplier.setId(1);
        savedSupplier.setName("Fornecedor Exemplo");
        savedSupplier.setLegalName("Fornecedor Exemplo Ltda.");
        savedSupplier.setTradeName("Fornecedor Exemplo");
        savedSupplier.setCnpj("12345678000199");
        savedSupplier.setContactName("Carlos Mendes");
        savedSupplier.setEmail("compras@empresa.test");
        savedSupplier.setPhone("1140001000");
        savedSupplier.setZipCode("13010000");
        savedSupplier.setStreet("Avenida Brasil");
        savedSupplier.setNumber("1000");
        savedSupplier.setDistrict("Centro");
        savedSupplier.setCity("Campinas");
        savedSupplier.setState("SP");
        savedSupplier.setStatus(true);

        when(supplierRepository.save(any(Supplier.class))).thenReturn(savedSupplier);

        SupplierResponse result = supplierService.create(request);

        assertThat(result.name()).isEqualTo("Fornecedor Exemplo");
        assertThat(result.cnpj()).isEqualTo("12345678000199");
        assertThat(result.contactName()).isEqualTo("Carlos Mendes");
        verify(supplierRepository).save(any(Supplier.class));
    }

    @Test
    @DisplayName("getSupplierById com id inexistente deve lancar excecao")
    void getSupplierById_idNaoExistente_deveLancarExcecao() {
        when(supplierRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> supplierService.findById(99));
    }

    @Test
    @DisplayName("updateSupplier com dados validos deve atualizar os campos corretamente")
    void updateSupplier_dadosValidos_deveAtualizarCamposCorretamente() {
        Supplier existing = new Supplier();
        existing.setId(1);
        existing.setName("Antigo");
        existing.setCnpj("11111111111111");
        existing.setEmail("antigo@email.com");
        existing.setPhone("11111111111");
        existing.setStatus(true);

        SupplierRequest request = validRequest()
                .name("Novo")
                .legalName("Nova Empresa Ltda.")
                .tradeName("Novo")
                .cnpj("22.222.222/2222-22")
                .email("novo@email.com")
                .phone("(11) 99999-9999")
                .zipCode("09090-000")
                .state("sp")
                .status(false)
                .build();

        when(supplierRepository.findById(1)).thenReturn(Optional.of(existing));
        when(supplierRepository.save(any(Supplier.class))).thenAnswer(invocation -> invocation.getArgument(0));

        SupplierResponse result = supplierService.update(1, request);

        assertThat(result.name()).isEqualTo("Novo");
        assertThat(result.cnpj()).isEqualTo("22222222222222");
        assertThat(result.phone()).isEqualTo("11999999999");
        assertThat(result.zipCode()).isEqualTo("09090000");
        assertThat(result.state()).isEqualTo("SP");
        assertThat(result.status()).isFalse();
        verify(supplierRepository).save(any(Supplier.class));
    }

    @Test
    @DisplayName("deleteSupplier deve delegar para o gerenciador de exclusao")
    void deleteSupplier_deveDelegarParaDeletionService() {
        supplierService.delete(1);

        verify(deletionService).delete(DeletionResource.SUPPLIER, 1);
    }

    private SupplierRequest.SupplierRequestBuilder validRequest() {
        return SupplierRequest.builder()
                .name("Fornecedor Exemplo")
                .legalName("Fornecedor Exemplo Ltda.")
                .tradeName("Fornecedor Exemplo")
                .cnpj("12.345.678/0001-99")
                .stateRegistration("244987321118")
                .contactName("Carlos Mendes")
                .email("compras@empresa.test")
                .phone("(11) 4000-1000")
                .address("")
                .zipCode("13010-000")
                .street("Avenida Brasil")
                .number("1000")
                .district("Centro")
                .complement("")
                .city("Campinas")
                .state("SP")
                .status(true);
    }
}
