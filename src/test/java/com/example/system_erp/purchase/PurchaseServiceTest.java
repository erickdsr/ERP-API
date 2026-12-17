



package com.example.system_erp.purchase;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.system_erp.employee.entity.Employee;
import com.example.system_erp.employee.repository.EmployeeRepository;
import com.example.system_erp.product.entity.Product;
import com.example.system_erp.product.repository.ProductRepository;
import com.example.system_erp.purchase.dto.PurchaseDeletionResponse;
import com.example.system_erp.purchase.dto.PurchaseItem;
import com.example.system_erp.purchase.dto.PurchaseRequest;
import com.example.system_erp.purchase.dto.PurchaseResponse;
import com.example.system_erp.purchase.entity.Purchase;
import com.example.system_erp.purchase.enums.PurchaseDeletionAction;
import com.example.system_erp.purchase.enums.Status;
import com.example.system_erp.purchase.mapper.PurchaseMapper;
import com.example.system_erp.purchase.repository.PurchaseItemRepository;
import com.example.system_erp.purchase.repository.PurchaseRepository;
import com.example.system_erp.purchase.service.PurchaseService;
import com.example.system_erp.purchase.validator.PurchaseValidator;
import com.example.system_erp.stock.repository.StockMovementRepository;
import com.example.system_erp.stock.service.StockService;
import com.example.system_erp.supplier.entity.Supplier;
import com.example.system_erp.supplier.repository.SupplierRepository;

@ExtendWith(MockitoExtension.class)
class PurchaseServiceTest {
    @BeforeEach
    void authenticateManager() {
        SecurityContextHolder.getContext().setAuthentication(
                new TestingAuthenticationToken("manager", null, "ROLE_MANAGER"));
    }

    @AfterEach
    void clearAuthentication() {
        SecurityContextHolder.clearContext();
    }


    @Mock
    private PurchaseRepository purchaseRepository;

    @Mock
    private PurchaseItemRepository purchaseItemRepository;

    @Mock
    private SupplierRepository supplierRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private StockService stockService;

    @Mock
    private StockMovementRepository stockMovementRepository;

    @Spy
    private PurchaseMapper purchaseMapper;

    @Spy
    private PurchaseValidator purchaseValidator;

    @InjectMocks
    private PurchaseService purchaseService;

    @Test
    void hidesCostsFromBuyer() {
        SecurityContextHolder.getContext().setAuthentication(
                new TestingAuthenticationToken("buyer", null, "ROLE_BUYER"));
        var purchase = newPurchase();
        purchase.setTotal(BigDecimal.TEN);
        var item = newPurchaseItem();
        item.setSubtotal(BigDecimal.TEN);
        item.setUnitCost(BigDecimal.ONE);
        purchase.getItems().add(item);
        var response = purchaseMapper.toResponse(purchase);
        assertThat(response.total()).isNull();
        assertThat(response.items().getFirst().unitCost()).isNull();
        assertThat(response.items().getFirst().subtotal()).isNull();
    }

    private Purchase newPurchase() {
        return new Purchase(null, null, null, null, null, true, null, null, null, new ArrayList<>());
    }

    private com.example.system_erp.purchase.entity.PurchaseItem newPurchaseItem() {
        return new com.example.system_erp.purchase.entity.PurchaseItem(null, null, null, null, null, null);
    }

    @Test
    @DisplayName("createPurchase com dados válidos deve criar a compra com status PENDENTE")
    void createPurchase_dadosValidos_deveCriarCompraComStatusPendente() {
        // Arrange
        Supplier supplier = new Supplier();
        supplier.setId(1);
        Employee employee = new Employee();
        employee.setId(2);
        Product product = product(10L);

        when(supplierRepository.findById(1)).thenReturn(Optional.of(supplier));
        when(employeeRepository.findById(2)).thenReturn(Optional.of(employee));
        when(productRepository.findById(10L)).thenReturn(Optional.of(product));
        when(purchaseRepository.save(any(Purchase.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PurchaseRequest request = PurchaseRequest.builder()
                .supplierId(1)
                .notes("Compra teste")
                .items(List.of(PurchaseItem.builder()
                        .productId(10L)
                        .quantity(2)
                        .unitCost(new BigDecimal("10.00"))
                        .build()))
                .build();

        // Act
        PurchaseResponse result = purchaseService.create(request, 2);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.status()).isEqualTo(Status.PENDENTE);
        assertThat(result.total()).isEqualByComparingTo("20.00");
        assertThat(result.notes()).isEqualTo("Compra teste");
    }

    @Test
    @DisplayName("createPurchase deve calcular o total corretamente")
    void createPurchase_deveCalcularTotalCorretamente() {
        // Arrange
        Supplier supplier = new Supplier();
        supplier.setId(1);
        Employee employee = new Employee();
        employee.setId(2);
        Product product = product(10L);

        when(supplierRepository.findById(1)).thenReturn(Optional.of(supplier));
        when(employeeRepository.findById(2)).thenReturn(Optional.of(employee));
        when(productRepository.findById(10L)).thenReturn(Optional.of(product));
        when(purchaseRepository.save(any(Purchase.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PurchaseRequest request = PurchaseRequest.builder()
                .supplierId(1)
                .items(List.of(PurchaseItem.builder()
                        .productId(10L)
                        .quantity(3)
                        .unitCost(new BigDecimal("4.50"))
                        .build()))
                .build();

        // Act
        PurchaseResponse result = purchaseService.create(request, 2);

        // Assert
        assertThat(result.total()).isEqualByComparingTo("13.50");
    }

    @Test
    @DisplayName("confirmPurchase deve chamar registerMovement para cada item da compra")
    void confirmPurchase_deveCharmarRegisterMovementEntradaParaCadaItem() {
        // Arrange
        Purchase purchase = newPurchase();
        purchase.setId(1);
        purchase.setStatus(Status.PENDENTE);
        Employee employee = new Employee();
        employee.setId(2);
        purchase.setEmployee(employee);

        com.example.system_erp.purchase.entity.PurchaseItem item1 = newPurchaseItem();
        item1.setProduct(product(10L));
        item1.setQuantity(2);
        com.example.system_erp.purchase.entity.PurchaseItem item2 = newPurchaseItem();
        item2.setProduct(product(11L));
        item2.setQuantity(1);
        purchase.setItems(List.of(item1, item2));

        Supplier supplier = new Supplier();
        supplier.setId(3);
        purchase.setSupplier(supplier);
        when(supplierRepository.findLockedByIdAndStatusTrue(3)).thenReturn(Optional.of(supplier));
        when(purchaseRepository.findLockedById(1)).thenReturn(Optional.of(purchase));
        when(purchaseRepository.save(any(Purchase.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        when(productRepository.findByIdInAndActiveTrueOrderByIdAsc(List.of(10L, 11L)))
                .thenReturn(List.of(item1.getProduct(), item2.getProduct()));
        Employee actor = new Employee();
        actor.setId(9);
        when(employeeRepository.getReferenceById(9)).thenReturn(actor);
        purchaseService.confirm(1, 9);

        // Assert
        verify(stockService, org.mockito.Mockito.times(2)).registerMovement(any(Product.class), org.mockito.Mockito.same(actor), any(), any(Integer.class), any(String.class), org.mockito.Mockito.same(purchase));
    }

    @Test
    @DisplayName("confirmPurchase deve alterar o status para RECEBIDA")
    void confirmPurchase_deveAlterarStatusParaRecebida() {
        // Arrange
        Purchase purchase = newPurchase();
        purchase.setId(1);
        purchase.setStatus(Status.PENDENTE);
        purchase.setItems(List.of());
        Supplier supplier = new Supplier();
        supplier.setId(3);
        purchase.setSupplier(supplier);
        when(supplierRepository.findLockedByIdAndStatusTrue(3)).thenReturn(Optional.of(supplier));
        when(purchaseRepository.findLockedById(1)).thenReturn(Optional.of(purchase));
        when(purchaseRepository.save(any(Purchase.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        PurchaseResponse result = purchaseService.confirm(1, 9);

        // Assert
        assertThat(result.status()).isEqualTo(Status.RECEBIDA);
    }

    @Test
    @DisplayName("confirmPurchase com status diferente de PENDENTE deve lançar exceção")
    void confirmPurchase_statusNaoPendente_deveLancarExcecao() {
        // Arrange
        Purchase purchase = newPurchase();
        purchase.setStatus(Status.RECEBIDA);
        when(purchaseRepository.findLockedById(1)).thenReturn(Optional.of(purchase));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> purchaseService.confirm(1, 9));
        verify(stockService, never()).registerMovement(any(), any(), any(), any(), any(), any());
    }

    @Test
    @DisplayName("cancelPurchase com status RECEBIDA deve lançar exceção")
    void cancelPurchase_statusRecebida_deveLancarExcecao() {
        // Arrange
        Purchase purchase = newPurchase();
        purchase.setStatus(Status.RECEBIDA);
        when(purchaseRepository.findLockedById(1)).thenReturn(Optional.of(purchase));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> purchaseService.cancel(1));
        verify(purchaseRepository, never()).save(any());
    }

    @Test
    @DisplayName("cancelPurchase deve alterar o status para CANCELADA")
    void cancelPurchase_deveAlterarStatusParaCancelada() {
        // Arrange
        Purchase purchase = newPurchase();
        purchase.setStatus(Status.PENDENTE);
        when(purchaseRepository.findLockedById(1)).thenReturn(Optional.of(purchase));
        when(purchaseRepository.save(any(Purchase.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        PurchaseResponse result = purchaseService.cancel(1);

        // Assert
        assertThat(result.status()).isEqualTo(Status.CANCELADA);
    }

    @Test
    @DisplayName("deletePurchase pendente sem movimentacoes deve excluir fisicamente sem apagar fornecedor ou produto")
    void deletePurchase_pendenteSemMovimentacoes_deveExcluirFisicamente() {
        Supplier supplier = new Supplier();
        supplier.setId(1);
        Product product = product(10L);

        Purchase purchase = newPurchase();
        purchase.setId(1);
        purchase.setSupplier(supplier);
        purchase.setStatus(Status.PENDENTE);

        com.example.system_erp.purchase.entity.PurchaseItem item = newPurchaseItem();
        item.setProduct(product);
        item.setPurchase(purchase);
        purchase.setItems(List.of(item));

        when(purchaseRepository.findLockedById(1)).thenReturn(Optional.of(purchase));
        when(stockMovementRepository.countByPurchaseId(1)).thenReturn(0L);

        PurchaseDeletionResponse result = purchaseService.delete(1);

        assertThat(result.action()).isEqualTo(PurchaseDeletionAction.DELETED);
        verify(purchaseRepository).flush();
        verify(purchaseRepository).delete(purchase);
        verify(supplierRepository, never()).delete(any());
        verify(productRepository, never()).delete(any());
    }

    private Product product(Long id) {
        Product product = org.mockito.Mockito.mock(Product.class);
        org.mockito.Mockito.lenient().when(product.getId()).thenReturn(id);
        org.mockito.Mockito.lenient().when(product.isActive()).thenReturn(true);
        return product;
    }

    @Test
    @DisplayName("deletePurchase recebida deve desativar e preservar historico")
    void deletePurchase_recebida_deveDesativar() {
        Purchase purchase = newPurchase();
        purchase.setId(2);
        purchase.setStatus(Status.RECEBIDA);
        purchase.setActive(true);
        purchase.setItems(List.of(newPurchaseItem(), newPurchaseItem()));

        when(purchaseRepository.findLockedById(2)).thenReturn(Optional.of(purchase));
        when(stockMovementRepository.countByPurchaseId(2)).thenReturn(2L);
        when(purchaseRepository.save(any(Purchase.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PurchaseDeletionResponse result = purchaseService.delete(2);

        assertThat(result.action()).isEqualTo(PurchaseDeletionAction.DEACTIVATED);
        assertThat(purchase.getActive()).isFalse();
        assertThat(result.dependencies()).containsEntry("purchaseItems", 2L).containsEntry("stockMovements", 2L);
        verify(purchaseRepository, never()).delete(any(Purchase.class));
        verify(purchaseRepository, never()).flush();
    }

    @Test
    @DisplayName("deletePurchase cancelada com historico deve desativar")
    void deletePurchase_canceladaComHistorico_deveDesativar() {
        Purchase purchase = newPurchase();
        purchase.setId(3);
        purchase.setStatus(Status.CANCELADA);
        purchase.setActive(true);
        purchase.setItems(List.of());

        when(purchaseRepository.findLockedById(3)).thenReturn(Optional.of(purchase));
        when(stockMovementRepository.countByPurchaseId(3)).thenReturn(1L);
        when(purchaseRepository.save(any(Purchase.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PurchaseDeletionResponse result = purchaseService.delete(3);

        assertThat(result.action()).isEqualTo(PurchaseDeletionAction.DEACTIVATED);
        assertThat(purchase.getActive()).isFalse();
        verify(purchaseRepository, never()).delete(any(Purchase.class));
    }
}
