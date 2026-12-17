package com.example.system_erp.sale;

import com.example.system_erp.stock.exception.StockBusinessRuleException;
import com.example.system_erp.stock.service.StockService;
import com.example.system_erp.stock.dto.StockRequest;
import com.example.system_erp.supplier.entity.Supplier;
import com.example.system_erp.purchase.service.PurchaseService;
import com.example.system_erp.purchase.exception.PurchaseBusinessRuleException;
import com.example.system_erp.purchase.dto.PurchaseRequest;
import com.example.system_erp.purchase.entity.Purchase;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.Executors;
import java.util.concurrent.CyclicBarrier;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.test.annotation.DirtiesContext;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import com.example.system_erp.sale.exception.SaleBusinessRuleException;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import com.example.system_erp.category.entity.Category;
import com.example.system_erp.category.repository.CategoryRepository;
import com.example.system_erp.client.entity.Client;
import com.example.system_erp.client.repository.ClientRepository;
import com.example.system_erp.employee.entity.Employee;
import com.example.system_erp.employee.repository.EmployeeRepository;
import com.example.system_erp.paymentMethod.entity.PaymentMethod;
import com.example.system_erp.paymentMethod.repository.PaymentMethodRepository;
import com.example.system_erp.product.entity.Product;
import com.example.system_erp.product.enums.Unit;
import com.example.system_erp.product.repository.ProductRepository;
import com.example.system_erp.role.entity.Role;
import com.example.system_erp.role.repository.RoleRepository;
import com.example.system_erp.sale.dto.SaleItem;
import com.example.system_erp.sale.dto.SalePayment;
import com.example.system_erp.sale.dto.SaleRequest;
import com.example.system_erp.sale.dto.SaleResponse;
import com.example.system_erp.sale.enums.SaleStatus;
import com.example.system_erp.sale.repository.SaleRepository;
import com.example.system_erp.sale.service.SaleService;
import com.example.system_erp.stock.entity.Stock;
import com.example.system_erp.stock.enums.StockMovementType;
import com.example.system_erp.stock.repository.StockMovementRepository;
import com.example.system_erp.stock.repository.StockRepository;

import jakarta.persistence.EntityManager;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:sales;DB_CLOSE_DELAY=-1;MODE=PostgreSQL")
@AutoConfigureMockMvc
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

        SaleRequest firstRequest = saleRequest(data.client.getId(), data.product.getId(), data.paymentMethod.getId(), 2);
        SaleRequest secondRequest = saleRequest(data.client.getId(), data.product.getId(), data.paymentMethod.getId(), 1);
        SaleRequest thirdRequest = saleRequest(data.client.getId(), data.product.getId(), data.paymentMethod.getId(), 3);

        SaleResponse firstSale = saleService.create(firstRequest, data.employee.getId());
        SaleResponse secondSale = saleService.create(secondRequest, data.employee.getId());
        SaleResponse thirdSale = saleService.create(thirdRequest, data.employee.getId());

        entityManager.flush();
        entityManager.clear();

        assertThat(saleRepository.findById(firstSale.id())).isPresent();
        assertThat(saleService.list(org.springframework.data.domain.PageRequest.of(0, 20)).getContent())
                .extracting(SaleResponse::id)
                .contains(firstSale.id(), secondSale.id(), thirdSale.id());
        var firstPage = saleService.list(org.springframework.data.domain.PageRequest.of(
                0, 2, org.springframework.data.domain.Sort.by("id").ascending()));
        var secondPage = saleService.list(org.springframework.data.domain.PageRequest.of(
                1, 2, org.springframework.data.domain.Sort.by("id").ascending()));
        assertThat(firstPage.getTotalElements()).isEqualTo(3);
        assertThat(firstPage.getContent()).extracting(SaleResponse::id)
                .containsExactly(firstSale.id(), secondSale.id());
        assertThat(secondPage.getContent()).extracting(SaleResponse::id)
                .containsExactly(thirdSale.id());

        SaleResponse persistedSale = saleService.findById(firstSale.id());
        assertThat(persistedSale.items()).hasSize(1);
        assertThat(persistedSale.payments()).hasSize(1);
        assertThat(persistedSale.status()).isEqualTo(SaleStatus.PENDENTE);

        saleService.finalize(firstSale.id(), data.employee.getId());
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

    @Autowired
    private TransactionTemplate transactions;

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    @DirtiesContext
    void concurrentSalesCannotOverdrawStock() throws Exception {
        TestData data = transactions.execute(status -> createTestData());
        var request = saleRequest(data.client.getId(), data.product.getId(), data.paymentMethod.getId(), 7);
        var first = saleService.create(request, data.employee.getId());
        var second = saleService.create(request, data.employee.getId());
        var start = new CyclicBarrier(2);
        try (var pool = Executors.newFixedThreadPool(2)) {
            var results = List.of(first, second).stream().map(sale -> pool.submit(() -> {
                start.await(5, TimeUnit.SECONDS);
                try {
                    saleService.finalize(sale.id(), data.employee.getId());
                    return true;
                } catch (StockBusinessRuleException ex) {
                    return false;
                }
            })).toList();
            assertThat(List.of(results.getFirst().get(), results.getLast().get()))
                    .containsExactlyInAnyOrder(true, false);
        }
        assertThat(stockRepository.findByProductId(data.product.getId()).orElseThrow().getQuantity()).isEqualTo(3);
        assertThat(stockMovementRepository.findByProductId(data.product.getId())).hasSize(1);
        assertThat(saleService.list(org.springframework.data.domain.PageRequest.of(0, 20)).getContent()).extracting(SaleResponse::status)
                .containsExactlyInAnyOrder(SaleStatus.PENDENTE, SaleStatus.FINALIZADA);
    }

    @Autowired
    private PurchaseService purchaseService;

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    @DirtiesContext
    void concurrentConfirmationsCreditTheSamePurchaseOnlyOnce() throws Exception {
        var data = transactions.execute(status -> createTestData());
        var request = transactions.execute(status -> purchaseRequest(data));
        var purchase = purchaseService.create(request, data.employee.getId());
        var start = new CyclicBarrier(2);
        try (var pool = Executors.newFixedThreadPool(2)) {
            java.util.concurrent.Callable<Boolean> confirm = () -> {
                start.await(5, TimeUnit.SECONDS);
                try {
                    purchaseService.confirm(purchase.id(), data.employee.getId());
                    return true;
                } catch (PurchaseBusinessRuleException ex) {
                    return false;
                }
            };
            var first = pool.submit(confirm);
            var second = pool.submit(confirm);
            assertThat(List.of(first.get(10, TimeUnit.SECONDS), second.get(10, TimeUnit.SECONDS)))
                    .containsExactlyInAnyOrder(true, false);
        }
        assertThat(stockMovementRepository.countByPurchaseId(purchase.id())).isOne();
        assertThat(stockRepository.findByProductId(data.product.getId()).orElseThrow().getQuantity()).isEqualTo(14);
    }

    @Test
    void receiptAndDeletionKeepMovementLinkedToPurchase() {
        var data = createTestData();
        var request = purchaseRequest(data);
        var purchase = purchaseService.create(request, data.employee.getId());
        purchaseService.confirm(purchase.id(), data.employee.getId());
        entityManager.flush();
        entityManager.clear();
        var movement = stockMovementRepository.findByProductId(data.product.getId()).getFirst();
        movement.setReason("Edited description");
        entityManager.flush();
        entityManager.clear();
        purchaseService.delete(purchase.id());
        entityManager.flush();
        assertThat(purchaseService.findById(purchase.id()).active()).isFalse();
        assertThat(stockMovementRepository.countByPurchaseId(purchase.id())).isOne();
        assertThat(stockRepository.findByProductId(data.product.getId()).orElseThrow().getQuantity()).isEqualTo(14);
    }

    @Test
    void pendingPurchaseDeletionRemovesOnlyDraft() {
        var data = createTestData();
        var request = purchaseRequest(data);
        var draft = purchaseService.create(request, data.employee.getId());
        entityManager.flush();
        entityManager.clear();
        Integer itemId = draftItemId(draft.id());
        purchaseService.delete(draft.id());
        entityManager.flush();
        entityManager.clear();
        assertThat(entityManager.find(Purchase.class, draft.id())).isNull();
        assertThat(productRepository.findById(data.product.getId())).isPresent();
        assertThat(entityManager.find(com.example.system_erp.purchase.entity.PurchaseItem.class, itemId)).isNull();
    }

    private Integer draftItemId(Integer id) {
        return entityManager.find(Purchase.class, id)
                .getItems().getFirst().getId();
    }

    @Autowired
    private StockService stockService;

    @Test
    void positiveOpeningBalanceCreatesEntry() {
        var data = createTestData();
        var original = data.product;
        var product = new Product(null, "Opening", null, null, "Test", "Brand", null,
                original.getCategory(), Unit.UN, BigDecimal.ONE, BigDecimal.TEN, true, null, null);
        productRepository.save(product);
        var request = new StockRequest(product.getId(), 6, 1, null);
        var response = stockService.create(request, data.employee.getId());
        entityManager.flush();
        entityManager.clear();
        assertThat(response.quantity()).isEqualTo(6);
        assertThat(stockMovementRepository.findByProductId(product.getId())).singleElement().satisfies(entry -> {
            assertThat(entry.getPreviousBalance()).isZero();
            assertThat(entry.getCurrentBalance()).isEqualTo(6);
            assertThat(entry.getEmployee().getId()).isEqualTo(data.employee.getId());
        });
    }

    @Autowired
    private MockMvc mvc;

    @Test
    void createsDocumentsUsingAuthenticatedEmployeeAndServerTotals() throws Exception {
        var data = createTestData();
        var supplier = new Supplier();
        supplier.setName("HTTP supplier");
        supplier.setCnpj("12345678000195");
        entityManager.persist(supplier);
        var actor = SecurityMockMvcRequestPostProcessors.jwt()
                .jwt(jwt -> jwt.claim("employee_id", data.employee.getId().toString()))
                .authorities(new SimpleGrantedAuthority("ROLE_MANAGER"));
        mvc.perform(post("/sales").with(actor).contentType("application/json").content("""
                {"employeeId":999999,"clientId":%d,"items":[{"productId":%d,"quantity":2,"unitPrice":1}],
                 "payments":[{"paymentMethodId":%d,"amount":20}]}
                """.formatted(data.client.getId(), data.product.getId(), data.paymentMethod.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.employeeId").value(data.employee.getId()))
                .andExpect(jsonPath("$.total").value(20.0));
        mvc.perform(post("/purchases").with(actor).contentType("application/json").content("""
                {"employeeId":999999,"supplierId":%d,
                 "items":[{"productId":%d,"quantity":2,"unitCost":3.50,"subtotal":1}]}
                """.formatted(supplier.getId(), data.product.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.employeeId").value(data.employee.getId()))
                .andExpect(jsonPath("$.total").value(7.0));
    }

    private PurchaseRequest purchaseRequest(TestData data) {
        var supplier = new Supplier();
        supplier.setName("Test supplier");
        supplier.setCnpj("12345678000195");
        entityManager.persist(supplier);
        return PurchaseRequest.builder()
                .supplierId(supplier.getId())
                .items(List.of(com.example.system_erp.purchase.dto.PurchaseItem.builder()
                        .productId(data.product.getId()).quantity(4).unitCost(BigDecimal.ONE).build()))
                .build();
    }

    @ParameterizedTest
    @ValueSource(strings = {"clients", "products"})
    void inactiveReferenceStopsFinalization(String table) {
        var data = createTestData();
        var request = saleRequest(data.client.getId(), data.product.getId(), data.paymentMethod.getId(), 2);
        var sale = saleService.create(request, data.employee.getId());
        deactivate(table, table.equals("clients") ? data.client.getId() : data.product.getId());

        assertThatThrownBy(() -> saleService.finalize(sale.id(), data.employee.getId()))
                .isInstanceOf(SaleBusinessRuleException.class);
        assertThat(saleService.findById(sale.id()).status()).isEqualTo(SaleStatus.PENDENTE);
        assertThat(saleService.cancel(sale.id()).status()).isEqualTo(SaleStatus.CANCELADA);
        assertNoMovements(data);
    }

    @ParameterizedTest
    @ValueSource(strings = {"suppliers", "products"})
    void inactiveReferenceStopsReceipt(String table) {
        var data = createTestData();
        var request = purchaseRequest(data);
        var purchase = purchaseService.create(request, data.employee.getId());
        deactivate(table, table.equals("suppliers") ? request.supplierId() : data.product.getId());

        assertThatThrownBy(() -> purchaseService.confirm(purchase.id(), data.employee.getId()))
                .isInstanceOf(PurchaseBusinessRuleException.class);
        assertThat(purchaseService.findById(purchase.id()).status().name()).isEqualTo("PENDENTE");
        assertThat(purchaseService.cancel(purchase.id()).status().name()).isEqualTo("CANCELADA");
        assertNoMovements(data);
    }

    private void deactivate(String table, long id) {
        entityManager.flush();
        assertThat(entityManager.createNativeQuery("update " + table + " set status = false where id = ?1")
                .setParameter(1, id).executeUpdate()).isOne();
        entityManager.clear();
    }

    private void assertNoMovements(TestData data) {
        assertThat(stockMovementRepository.findByProductId(data.product.getId())).isEmpty();
        assertThat(stockRepository.findByProductId(data.product.getId()).orElseThrow().getQuantity()).isEqualTo(10);
    }

    @Test
    void stockCanEditMetadataWithoutReadingOrChangingTheManagersCost() throws Exception {
        var data = createTestData();
        var supplierId = purchaseRequest(data).supplierId();
        var path = "/products/" + data.product.getId();
        var body = """
                {"name":"Updated","partNumber":"P-1","brand":"Test","supplierId":%d,
                 "categoryId":%d,"unit":"UN","salePrice":10,"status":true}
                """.formatted(supplierId, data.product.getCategory().getId());
        var manager = user("manager").roles("MANAGER");
        var stock = user("stock").roles("STOCK");
        var priced = body.replace("\"salePrice\"", "\"costPrice\":7,\"salePrice\"");
        mvc.perform(put(path).with(manager).contentType("application/json").content(priced))
                .andExpect(status().isOk()).andExpect(jsonPath("$.costPrice").value(7.0));
        entityManager.flush();
        entityManager.clear();
        mvc.perform(put(path).with(stock).contentType("application/json").content(body.replace("Updated", "Operational")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.costPrice").doesNotExist());
        mvc.perform(put(path).with(stock).contentType("application/json").content(priced))
                .andExpect(status().isForbidden()).andExpect(jsonPath("$.code").value("ACCESS_DENIED"));
        entityManager.flush();
        entityManager.clear();
        mvc.perform(get(path).with(manager)).andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Operational")).andExpect(jsonPath("$.costPrice").value(7.0));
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

    private SaleRequest saleRequest(Integer clientId, Long productId, Integer paymentMethodId, int quantity) {
        BigDecimal total = BigDecimal.TEN.multiply(BigDecimal.valueOf(quantity));

        return SaleRequest.builder()
                .clientId(clientId)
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

