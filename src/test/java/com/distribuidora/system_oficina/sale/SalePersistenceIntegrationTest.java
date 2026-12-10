package com.distribuidora.system_oficina.sale;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import com.distribuidora.system_oficina.category.entity.Category;
import com.distribuidora.system_oficina.category.repository.CategoryRepository;
import com.distribuidora.system_oficina.client.entity.Client;
import com.distribuidora.system_oficina.client.repository.ClientRepository;
import com.distribuidora.system_oficina.employee.entity.Employee;
import com.distribuidora.system_oficina.employee.repository.EmployeeRepository;
import com.distribuidora.system_oficina.paymentMethod.entity.PaymentMethod;
import com.distribuidora.system_oficina.paymentMethod.repository.PaymentMethodRepository;
import com.distribuidora.system_oficina.product.entity.Product;
import com.distribuidora.system_oficina.product.enums.Unit;
import com.distribuidora.system_oficina.product.repository.ProductRepository;
import com.distribuidora.system_oficina.role.entity.Role;
import com.distribuidora.system_oficina.role.repository.RoleRepository;
import com.distribuidora.system_oficina.sale.dto.SaleItem;
import com.distribuidora.system_oficina.sale.dto.SalePayment;
import com.distribuidora.system_oficina.sale.dto.SaleRequest;
import com.distribuidora.system_oficina.sale.dto.SaleResponse;
import com.distribuidora.system_oficina.sale.enums.SaleStatus;
import com.distribuidora.system_oficina.sale.repository.SaleRepository;
import com.distribuidora.system_oficina.sale.service.SaleService;
import com.distribuidora.system_oficina.stock.entity.Stock;
import com.distribuidora.system_oficina.stock.enums.StockMovementType;
import com.distribuidora.system_oficina.stock.repository.StockMovementRepository;
import com.distribuidora.system_oficina.stock.repository.StockRepository;

import jakarta.persistence.EntityManager;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class SalePersistenceIntegrationTest {

    @Autowired
    private SaleService saleService;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private PaymentMethodRepository paymentMethodRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private SaleRepository saleRepository;

    @Autowired
    private StockRepository stockRepository;

    @Autowired
    private StockMovementRepository stockMovementRepository;

    @Test
    @DisplayName("createSale deve persistir venda, itens, pagamentos e gerar movimentacao ao finalizar")
    void createSale_devePersistirVendaItensPagamentosEMovimentacaoAoFinalizar() {
        TestData data = createTestData();

        SaleRequest firstRequest = saleRequest(data.client.getId(), data.employee.getId(), data.product.getId(), data.paymentMethod.getId(), 2);
        SaleRequest secondRequest = saleRequest(data.client.getId(), data.employee.getId(), data.product.getId(), data.paymentMethod.getId(), 1);
        SaleRequest thirdRequest = saleRequest(data.client.getId(), data.employee.getId(), data.product.getId(), data.paymentMethod.getId(), 3);

        SaleResponse firstSale = saleService.create(firstRequest);
        SaleResponse secondSale = saleService.create(secondRequest);
        SaleResponse thirdSale = saleService.create(thirdRequest);

        entityManager.flush();
        entityManager.clear();

        assertThat(saleRepository.findById(firstSale.id())).isPresent();
        assertThat(saleService.list())
                .extracting(SaleResponse::id)
                .contains(firstSale.id(), secondSale.id(), thirdSale.id());

        SaleResponse persistedSale = saleService.findById(firstSale.id());
        assertThat(persistedSale.items()).hasSize(1);
        assertThat(persistedSale.payments()).hasSize(1);
        assertThat(persistedSale.status()).isEqualTo(SaleStatus.PENDENTE);

        saleService.finalize(firstSale.id());
        entityManager.flush();
        entityManager.clear();

        Stock updatedStock = stockRepository.findByProductId(data.product.getId()).orElseThrow();
        assertThat(updatedStock.getQuantity()).isEqualTo(8);

        assertThat(stockMovementRepository.findByProductId(data.product.getId()))
                .anySatisfy(movement -> {
                    assertThat(movement.getType()).isEqualTo(StockMovementType.SAIDA);
                    assertThat(movement.getQuantity()).isEqualTo(2);
                    assertThat(movement.getReason()).isEqualTo("Venda #" + firstSale.id());
                    assertThat(movement.getPreviousBalance()).isEqualTo(10);
                    assertThat(movement.getCurrentBalance()).isEqualTo(8);
                });
    }

    private TestData createTestData() {
        Role role = new Role(null, null, null, null);
        role.setName("SALESPERSON");
        role.setDescription("Vendedor");
        role = roleRepository.save(role);

        Employee employee = new Employee();
        employee.setName("Vendedor Teste");
        employee.setCpf("12345678901");
        employee.setEmail("vendedor.persistencia@test.local");
        employee.setPassword("secret");
        employee.setPhone("11999999999");
        employee.setRole(role);
        employee = employeeRepository.save(employee);

        Client client = new Client();
        client.setName("Cliente Teste");
        client.setEmail("cliente.persistencia@test.local");
        client.setPhone("11988888888");
        client.setCpfCnpj("12345678909");
        client.setClientType("PF");
        client = clientRepository.save(client);

        Category category = new Category(null, "Categoria Teste Vendas", null, true, null);
        category = categoryRepository.save(category);

        Product product = new Product(
                null,
                "Produto Teste Vendas",
                null,
                null,
                null,
                null,
                null,
                category,
                Unit.UN,
                new BigDecimal("5.00"),
                new BigDecimal("10.00"),
                true,
                null,
                null);
        product = productRepository.save(product);

        Stock stock = new Stock();
        stock.setProduct(product);
        stock.setQuantity(10);
        stock.setMinQuantity(1);
        stock = stockRepository.save(stock);

        PaymentMethod paymentMethod = new PaymentMethod();
        paymentMethod.setName("Pix Teste");
        paymentMethod = paymentMethodRepository.save(paymentMethod);

        entityManager.flush();
        entityManager.clear();

        return new TestData(client, employee, product, paymentMethod, stock);
    }

    private SaleRequest saleRequest(Integer clientId, Integer employeeId, Long productId, Integer paymentMethodId, int quantity) {
        BigDecimal total = BigDecimal.TEN.multiply(BigDecimal.valueOf(quantity));

        return SaleRequest.builder()
                .clientId(clientId)
                .employeeId(employeeId)
                .discount(BigDecimal.ZERO)
                .notes("Venda de persistencia")
                .items(List.of(SaleItem.builder()
                        .productId(productId)
                        .quantity(quantity)
                        .unitPrice(BigDecimal.TEN)
                        .discount(BigDecimal.ZERO)
                        .build()))
                .payments(List.of(SalePayment.builder()
                        .paymentMethodId(paymentMethodId)
                        .amount(total)
                        .build()))
                .build();
    }

    private record TestData(
            Client client,
            Employee employee,
            Product product,
            PaymentMethod paymentMethod,
            Stock stock) {
    }
}

