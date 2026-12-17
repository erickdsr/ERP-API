package com.example.system_erp.product;

import java.util.List;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.system_erp.category.entity.Category;
import com.example.system_erp.category.repository.CategoryRepository;
import com.example.system_erp.deletion.DeletionService;
import com.example.system_erp.product.dto.ProductRequest;
import com.example.system_erp.product.dto.ProductResponse;
import com.example.system_erp.product.entity.Product;
import com.example.system_erp.product.enums.Unit;
import com.example.system_erp.product.exception.ProductNotFoundException;
import com.example.system_erp.product.exception.ProductRelatedEntityNotFoundException;
import com.example.system_erp.product.mapper.ProductMapper;
import com.example.system_erp.product.repository.ProductRepository;
import com.example.system_erp.product.service.ProductService;
import com.example.system_erp.product.validator.ProductValidator;
import com.example.system_erp.supplier.entity.Supplier;
import com.example.system_erp.supplier.repository.SupplierRepository;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {
    @org.junit.jupiter.api.BeforeEach
    void manager() {
        SecurityContextHolder.getContext().setAuthentication(
                new TestingAuthenticationToken("manager", null, "ROLE_MANAGER"));
    }

    @org.junit.jupiter.api.AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void creationRequiresManagerAndCost() {
        var withoutCost = validRequest().toBuilder().costPrice(null).build();
        assertThrows(com.example.system_erp.product.exception.ProductBusinessRuleException.class,
                () -> productService.create(withoutCost));
        SecurityContextHolder.getContext().setAuthentication(
                new TestingAuthenticationToken("stock", null, "ROLE_STOCK"));
        assertThrows(org.springframework.security.access.AccessDeniedException.class,
                () -> productService.create(validRequest()));
        assertThrows(org.springframework.security.access.AccessDeniedException.class,
                () -> productService.update(1L, validRequest()));
        verify(productRepository, never()).save(any());
    }


    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private SupplierRepository supplierRepository;

    @Mock
    private ProductMapper productMapper;

    @Mock
    private ProductValidator productValidator;

    @Mock
    private DeletionService deletionService;

    @InjectMocks
    private ProductService productService;

    @Test
    void create_devePersistirProdutoMapeado() {
        Category category = new Category(1, "Categoria Teste", null, true, null);
        Supplier supplier = new Supplier();
        supplier.setId(2);
        supplier.setName("Fornecedor A");

        ProductRequest request = validRequest();
        Product product = product(1L, category, supplier);
        ProductResponse response = ProductResponse.builder()
                .id(1L)
                .name("Produto Teste")
                .categoryName("Categoria Teste")
                .supplierName("Fornecedor A")
                .brand("Mahle")
                .build();

        when(categoryRepository.findById(1)).thenReturn(Optional.of(category));
        when(supplierRepository.findById(2)).thenReturn(Optional.of(supplier));
        when(productMapper.toEntity(request, category, supplier)).thenReturn(product);
        when(productRepository.save(product)).thenReturn(product);
        when(productMapper.toResponse(product)).thenReturn(response);

        ProductResponse result = productService.create(request);

        assertThat(result.name()).isEqualTo("Produto Teste");
        assertThat(result.categoryName()).isEqualTo("Categoria Teste");
        assertThat(result.supplierName()).isEqualTo("Fornecedor A");
        assertThat(result.brand()).isEqualTo("Mahle");
        verify(productRepository).save(product);
    }

    @Test
    void create_comCategoriaInexistente_deveLancarExcecao() {
        when(categoryRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(ProductRelatedEntityNotFoundException.class,
                () -> productService.create(validRequestWithCategory(99)));

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void findById_comIdInexistente_deveLancarExcecao() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class, () -> productService.findById(99L));
    }

    private ProductRequest validRequest() {
        return validRequestWithCategory(1);
    }

    private ProductRequest validRequestWithCategory(Integer categoryId) {
        return ProductRequest.builder()
                .name("Produto Teste")
                .description("Produto genérico")
                .partNumber("PN-001")
                .barCode("7891234567890")
                .brand("Mahle")
                .categoryId(categoryId)
                .supplierId(2)
                .costPrice(new BigDecimal("10.00"))
                .salePrice(new BigDecimal("15.00"))
                .unit(Unit.UN)
                .status(true)
                .build();
    }

    @Test
    void rejectsInactiveCategory() {
        when(categoryRepository.findById(1)).thenReturn(Optional.of(new Category(1, "Inactive", null, false, null)));
        assertThrows(ProductRelatedEntityNotFoundException.class, () -> productService.create(validRequest()));
        verify(productRepository, never()).save(any());
    }

    @Test
    void onlyManagersSeeCost() {
        var product = product(1L, new Category(1, "Category", null, true, null), null);
        var mapper = new ProductMapper();
        var context = SecurityContextHolder.getContext();
        try {
            for (String role : List.of("STOCK", "BUYER", "SALESPERSON", "FINANCIAL", "MANAGER")) {
                context.setAuthentication(new TestingAuthenticationToken(
                        "user", null, "ROLE_" + role));
                var response = mapper.toResponse(product);
                assertThat(response.costPrice()).isEqualTo(role.equals("MANAGER") ? product.getCostPrice() : null);
                assertThat(response.salePrice()).isEqualTo(product.getSalePrice());
            }
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    private Product product(Long id, Category category, Supplier supplier) {
        return new Product(
                id,
                "Produto Teste",
                "Produto genérico",
                "7891234567890",
                "PN-001",
                "Mahle",
                supplier,
                category,
                Unit.UN,
                new BigDecimal("10.00"),
                new BigDecimal("15.00"),
                true,
                null,
                null);
    }
}
