package com.distribuidora.system_oficina.product.service;

import com.distribuidora.system_oficina.category.entity.Category;
import com.distribuidora.system_oficina.category.repository.CategoryRepository;
import com.distribuidora.system_oficina.deletion.DeletionReportDTO;
import com.distribuidora.system_oficina.deletion.DeletionService;
import com.distribuidora.system_oficina.product.dto.ProductRequestDTO;
import com.distribuidora.system_oficina.product.dto.ProductResponseDTO;
import com.distribuidora.system_oficina.product.entity.Product;
import com.distribuidora.system_oficina.product.exception.ProductNotFoundException;
import com.distribuidora.system_oficina.product.exception.ProductRelatedEntityNotFoundException;
import com.distribuidora.system_oficina.product.mapper.ProductMapper;
import com.distribuidora.system_oficina.product.repository.ProductRepository;
import com.distribuidora.system_oficina.product.validator.ProductValidator;
import com.distribuidora.system_oficina.supplier.entity.Supplier;
import com.distribuidora.system_oficina.supplier.repository.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;
    private final ProductMapper productMapper;
    private final ProductValidator productValidator;
    private final DeletionService deletionService;

    @Transactional(readOnly = true)
    public Page<ProductResponseDTO> findAll(boolean includeInactive, Pageable pageable) {
        Pageable pageRequest = pageable.getSort().isSorted()
                ? pageable
                : PageRequest.of(
                        pageable.getPageNumber(),
                        pageable.getPageSize(),
                        Sort.by("id").ascending());
        Page<Product> products = includeInactive
                ? productRepository.findAll(pageRequest)
                : productRepository.findAllByActive(true, pageRequest);
        return products.map(productMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public ProductResponseDTO findById(Long id) {
        return productRepository.findById(id)
                .map(productMapper::toResponse)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    @Transactional
    public ProductResponseDTO create(ProductRequestDTO dto) {
        Category category = findCategory(dto.categoryId());
        Supplier supplier = findSupplier(dto.supplierId());
        productValidator.validate(dto, null);

        Product product = productMapper.toEntity(dto, category, supplier);
        return productMapper.toResponse(productRepository.save(product));
    }

    @Transactional
    public ProductResponseDTO update(Long id, ProductRequestDTO dto) {
        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        Category category = findCategory(dto.categoryId());
        Supplier supplier = findSupplier(dto.supplierId());
        productValidator.validate(dto, existingProduct.getId());

        Product updatedProduct = productMapper.updatedEntity(existingProduct, dto, category, supplier);
        return productMapper.toResponse(productRepository.save(updatedProduct));
    }

    @Transactional
    public void delete(Long id) {
        deletionService.deleteProduct(id);
    }

    @Transactional(readOnly = true)
    public DeletionReportDTO getDeletionReport(Long id) {
        return deletionService.reportProduct(id);
    }

    private Category findCategory(Integer id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ProductRelatedEntityNotFoundException("Category", id));
    }

    private Supplier findSupplier(Integer id) {
        return supplierRepository.findById(id)
                .orElseThrow(() -> new ProductRelatedEntityNotFoundException("Supplier", id));
    }
}
