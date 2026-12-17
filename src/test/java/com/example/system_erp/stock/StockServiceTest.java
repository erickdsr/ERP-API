



package com.example.system_erp.stock;

import com.example.system_erp.stock.exception.StockBusinessRuleException;
import com.example.system_erp.stock.dto.StockRequest;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.system_erp.employee.entity.Employee;
import com.example.system_erp.product.entity.Product;
import com.example.system_erp.product.repository.ProductRepository;
import com.example.system_erp.stock.entity.Stock;
import com.example.system_erp.stock.entity.StockMovement;
import com.example.system_erp.stock.enums.StockMovementType;
import com.example.system_erp.stock.mapper.StockMapper;
import com.example.system_erp.stock.repository.StockMovementRepository;
import com.example.system_erp.stock.repository.StockRepository;
import com.example.system_erp.stock.service.StockService;
import com.example.system_erp.stock.validator.StockValidator;

@ExtendWith(MockitoExtension.class)
class StockServiceTest {

    @Mock
    private StockRepository stockRepository;

    @Mock
    private StockMovementRepository stockMovementRepository;

    @Mock
    private ProductRepository productRepository;

    @org.mockito.Spy
    private StockMapper stockMapper = new StockMapper();

    @org.mockito.Spy
    private StockValidator stockValidator = new StockValidator();

    @InjectMocks
    private StockService stockService;

    @Test
    @DisplayName("registerMovement com ENTRADA deve somar a quantidade ao estoque")
    void registerMovement_entrada_deveSomarQuantidadeAoEstoque() {
        // Arrange
        Product product = product(null);
        Employee employee = new Employee();
        Stock stock = new Stock();
        stock.setQuantity(10);
        when(stockRepository.findByProduct(product)).thenReturn(Optional.of(stock));
        when(stockRepository.save(any(Stock.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        stockService.registerMovement(product, employee, StockMovementType.ENTRADA, 3, "Entrada de teste");

        // Assert
        assertThat(stock.getQuantity()).isEqualTo(13);
        verify(stockRepository).save(stock);
        ArgumentCaptor<StockMovement> movementCaptor = ArgumentCaptor.forClass(StockMovement.class);
        verify(stockMovementRepository).save(movementCaptor.capture());
        assertThat(movementCaptor.getValue().getPreviousBalance()).isEqualTo(10);
        assertThat(movementCaptor.getValue().getCurrentBalance()).isEqualTo(13);
    }

    @Test
    @DisplayName("registerMovement com SAIDA deve subtrair a quantidade do estoque")
    void registerMovement_saida_deveSubtrairQuantidadeDoEstoque() {
        // Arrange
        Product product = product(null);
        Employee employee = new Employee();
        Stock stock = new Stock();
        stock.setQuantity(10);
        when(stockRepository.findByProduct(product)).thenReturn(Optional.of(stock));
        when(stockRepository.save(any(Stock.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        stockService.registerMovement(product, employee, StockMovementType.SAIDA, 4, "Saída de teste");

        // Assert
        assertThat(stock.getQuantity()).isEqualTo(6);
        verify(stockRepository).save(stock);
        verify(stockMovementRepository).save(any(StockMovement.class));
    }

    @Test
    @DisplayName("registerMovement com SAIDA deve lançar exceção quando estoque é insuficiente")
    void registerMovement_saidaComEstoqueInsuficiente_deveLancarExcecao() {
        // Arrange
        Product product = product(null);
        Employee employee = new Employee();
        Stock stock = new Stock();
        stock.setQuantity(3);
        when(stockRepository.findByProduct(product)).thenReturn(Optional.of(stock));

        // Act & Assert
        assertThrows(RuntimeException.class, () ->
            stockService.registerMovement(product, employee, StockMovementType.SAIDA, 10, "teste")
        );
        verify(stockRepository, never()).save(any());
        verify(stockMovementRepository, never()).save(any());
    }

    @Test
    @DisplayName("registerMovement com AJUSTE deve substituir a quantidade do estoque")
    void registerMovement_ajuste_deveSubstituirQuantidade() {
        // Arrange
        Product product = product(null);
        Employee employee = new Employee();
        Stock stock = new Stock();
        stock.setQuantity(5);
        when(stockRepository.findByProduct(product)).thenReturn(Optional.of(stock));
        when(stockRepository.save(any(Stock.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        stockService.registerMovement(product, employee, StockMovementType.AJUSTE, 8, "Ajuste de estoque");

        // Assert
        assertThat(stock.getQuantity()).isEqualTo(8);
        verify(stockRepository).save(stock);
        verify(stockMovementRepository).save(any(StockMovement.class));
    }

    @Test
    @DisplayName("registerMovement deve lançar exceção quando o estoque do produto não existe")
    void registerMovement_produtoNaoEncontrado_deveLancarExcecao() {
        // Arrange
        Product product = product(null);
        Employee employee = new Employee();
        when(stockRepository.findByProduct(product)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () ->
            stockService.registerMovement(product, employee, StockMovementType.ENTRADA, 1, "teste")
        );
        verify(stockRepository, never()).save(any());
        verify(stockMovementRepository, never()).save(any());
    }

    @Test
    @DisplayName("listLowStock deve retornar apenas os itens abaixo do estoque mínimo")
    void listLowStock_deveRetornarApenasEstoqueAbaixoDoMinimo() {
        // Arrange
        Stock lowStock = new Stock();
        lowStock.setQuantity(2);
        lowStock.setMinQuantity(5);
        Product product = product(10L);
        lowStock.setProduct(product);

        Stock regularStock = new Stock();
        regularStock.setQuantity(10);
        regularStock.setMinQuantity(5);
        Product regularProduct = product(11L);
        regularStock.setProduct(regularProduct);

        var pageable = org.springframework.data.domain.PageRequest.of(0, 20);
        when(stockRepository.findLowStock(pageable))
                .thenReturn(new org.springframework.data.domain.PageImpl<>(List.of(lowStock)));

        // Act
        var result = stockService.listLow(pageable).getContent();

        // Assert
        assertThat(result).hasSize(1);
        assertThat(result.get(0).quantity()).isEqualTo(2);
    }

    @Test
    @DisplayName("listLowStock sem estoque baixo deve retornar uma lista vazia")
    void listLowStock_semEstoqueBaixo_deveRetornarListaVazia() {
        // Arrange
        Stock stock = new Stock();
        stock.setQuantity(7);
        stock.setMinQuantity(5);

        var pageable = org.springframework.data.domain.PageRequest.of(0, 20);
        when(stockRepository.findLowStock(pageable))
                .thenReturn(new org.springframework.data.domain.PageImpl<Stock>(List.of()));

        // Act
        List<?> result = stockService.listLow(pageable).getContent();

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    void rejectsDirectBalanceAndProductChanges() {
        Stock stock = new Stock(1, product(5L), 4, 1, null, null);
        when(stockRepository.findLockedById(1)).thenReturn(Optional.of(stock));
        var changedBalance = new StockRequest(5L, 8, 1, null);
        var changedProduct = new StockRequest(6L, 4, 1, null);
        assertThrows(StockBusinessRuleException.class,
                () -> stockService.update(1, changedBalance));
        assertThrows(StockBusinessRuleException.class,
                () -> stockService.update(1, changedProduct));
        assertThat(stock.getQuantity()).isEqualTo(4);
        verify(stockRepository, never()).save(any());
    }

    private Product product(Long id) {
        Product product = org.mockito.Mockito.mock(Product.class);
        org.mockito.Mockito.lenient().when(product.getId()).thenReturn(id);
        return product;
    }
}
