package com.distribuidora.system_oficina.product;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.distribuidora.system_oficina.category.entity.Category;
import com.distribuidora.system_oficina.category.repository.CategoryRepository;
import com.distribuidora.system_oficina.deletion.DeletionService;
import com.distribuidora.system_oficina.product.dto.ProductRequestDTO;
import com.distribuidora.system_oficina.product.dto.ProductResponseDTO;
import com.distribuidora.system_oficina.product.entity.Product;
import com.distribuidora.system_oficina.product.enums.Unit;
import com.distribuidora.system_oficina.product.exception.ProductNotFoundException;
import com.distribuidora.system_oficina.product.exception.ProductRelatedEntityNotFoundException;
import com.distribuidora.system_oficina.product.mapper.ProductMapper;
import com.distribuidora.system_oficina.product.repository.ProductRepository;
import com.distribuidora.system_oficina.product.service.ProductService;
import com.distribuidora.system_oficina.product.validator.ProductValidator;
import com.distribuidora.system_oficina.supplier.entity.Supplier;
import com.distribuidora.system_oficina.supplier.repository.SupplierRepository;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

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
        Category category = new Category();
        category.setId(1);
        category.setName("Peças");
        Supplier supplier = new Supplier();
        supplier.setId(2);
        supplier.setName("Fornecedor A");

        ProductRequestDTO request = validRequest();
        Product product = product(1L, category, supplier);
        ProductResponseDTO response = ProductResponseDTO.builder()
                .id(1L)
                .name("Filtro de Óleo")
                .categoryName("Peças")
                .supplierName("Fornecedor A")
                .brand("Mahle")
                .build();

        when(categoryRepository.findById(1)).thenReturn(Optional.of(category));
        when(supplierRepository.findById(2)).thenReturn(Optional.of(supplier));
        when(productMapper.toEntity(request, category, supplier)).thenReturn(product);
        when(productRepository.save(product)).thenReturn(product);
        when(productMapper.toResponse(product)).thenReturn(response);

        ProductResponseDTO result = productService.create(request);

        assertThat(result.name()).isEqualTo("Filtro de Óleo");
        assertThat(result.categoryName()).isEqualTo("Peças");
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

    private ProductRequestDTO validRequest() {
        return validRequestWithCategory(1);
    }

    private ProductRequestDTO validRequestWithCategory(Integer categoryId) {
        return ProductRequestDTO.builder()
                .name("Filtro de Óleo")
                .description("Filtro automotivo")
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

    private Product product(Long id, Category category, Supplier supplier) {
        return new Product(
                id,
                "Filtro de Óleo",
                "Filtro automotivo",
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
