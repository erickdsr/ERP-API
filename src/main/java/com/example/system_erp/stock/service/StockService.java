package com.example.system_erp.stock.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.system_erp.employee.entity.Employee;
import com.example.system_erp.product.entity.Product;
import com.example.system_erp.product.exception.ProductNotFoundException;
import com.example.system_erp.product.repository.ProductRepository;
import com.example.system_erp.stock.dto.StockRequest;
import com.example.system_erp.stock.dto.StockResponse;
import com.example.system_erp.stock.entity.Stock;
import com.example.system_erp.stock.entity.StockMovement;
import com.example.system_erp.stock.enums.StockMovementType;
import com.example.system_erp.stock.exception.StockForProductNotFoundException;
import com.example.system_erp.stock.exception.StockNotFoundException;
import com.example.system_erp.stock.mapper.StockMapper;
import com.example.system_erp.stock.repository.StockMovementRepository;
import com.example.system_erp.stock.repository.StockRepository;
import com.example.system_erp.stock.validator.StockValidator;

@Service
@RequiredArgsConstructor
public class StockService {

    private final StockRepository stockRepository;
    private final StockMovementRepository stockMovementRepository;
    private final ProductRepository productRepository;
    private final StockMapper stockMapper;
    private final StockValidator stockValidator;

    @Transactional
    public StockResponse create(StockRequest dto) {
        Product product = findProduct(dto.productId());
        return stockMapper.toResponse(stockRepository.save(stockMapper.toEntity(dto, product)));
    }

    @Transactional(readOnly = true)
    public List<StockResponse> list() {
        return stockRepository.findAll().stream().map(stockMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public StockResponse findById(Integer id) {
        return stockMapper.toResponse(findStock(id));
    }

    @Transactional(readOnly = true)
    public List<StockResponse> listLow() {
        return stockRepository.findLowStock().stream().map(stockMapper::toResponse).toList();
    }

    @Transactional
    public StockResponse update(Integer id, StockRequest dto) {
        Stock existing = findStock(id);
        Product product = findProduct(dto.productId());
        Stock updated = stockMapper.updatedEntity(existing, dto, product);
        return stockMapper.toResponse(stockRepository.save(updated));
    }

    @Transactional(readOnly = true)
    public List<com.example.system_erp.stock.dto.StockMovement> listMovements() {
        return stockMovementRepository.findAll().stream().map(stockMapper::toMovementResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<com.example.system_erp.stock.dto.StockMovement> listMovementsByProduct(Long productId) {
        return stockMovementRepository.findByProductId(productId).stream()
                .map(stockMapper::toMovementResponse)
                .toList();
    }

    @Transactional
    public void registerMovement(
            Product product,
            Employee employee,
            StockMovementType type,
            Integer quantity,
            String reason) {
        Stock stock = stockRepository.findByProduct(product)
                .orElseThrow(() -> new StockForProductNotFoundException(product.getId()));
        stockValidator.validateMovement(stock, type, quantity);

        int previousBalance = stock.getQuantity();
        switch (type) {
            case ENTRADA -> stock.setQuantity(previousBalance + quantity);
            case SAIDA -> stock.setQuantity(previousBalance - quantity);
            case AJUSTE -> stock.setQuantity(quantity);
        }

        int currentBalance = stock.getQuantity();
        stockRepository.save(stock);
        StockMovement movement = stockMapper.toMovementEntity(
                product, employee, type, quantity, reason, previousBalance, currentBalance);
        stockMovementRepository.save(movement);
    }

    private Stock findStock(Integer id) {
        return stockRepository.findById(id).orElseThrow(() -> new StockNotFoundException(id));
    }

    private Product findProduct(Long id) {
        return productRepository.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
    }
}
