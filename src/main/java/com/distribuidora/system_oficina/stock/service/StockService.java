package com.distribuidora.system_oficina.stock.service;

import com.distribuidora.system_oficina.employee.entity.Employee;
import com.distribuidora.system_oficina.product.entity.Product;
import com.distribuidora.system_oficina.product.exception.ProductNotFoundException;
import com.distribuidora.system_oficina.product.repository.ProductRepository;
import com.distribuidora.system_oficina.stock.dto.StockMovementDTO;
import com.distribuidora.system_oficina.stock.dto.StockRequestDTO;
import com.distribuidora.system_oficina.stock.dto.StockResponseDTO;
import com.distribuidora.system_oficina.stock.entity.Stock;
import com.distribuidora.system_oficina.stock.entity.StockMovement;
import com.distribuidora.system_oficina.stock.enums.StockMovementType;
import com.distribuidora.system_oficina.stock.exception.StockForProductNotFoundException;
import com.distribuidora.system_oficina.stock.exception.StockNotFoundException;
import com.distribuidora.system_oficina.stock.mapper.StockMapper;
import com.distribuidora.system_oficina.stock.repository.StockMovementRepository;
import com.distribuidora.system_oficina.stock.repository.StockRepository;
import com.distribuidora.system_oficina.stock.validator.StockValidator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StockService {

    private final StockRepository stockRepository;
    private final StockMovementRepository stockMovementRepository;
    private final ProductRepository productRepository;
    private final StockMapper stockMapper;
    private final StockValidator stockValidator;

    @Transactional
    public StockResponseDTO create(StockRequestDTO dto) {
        Product product = findProduct(dto.productId());
        return stockMapper.toResponse(stockRepository.save(stockMapper.toEntity(dto, product)));
    }

    @Transactional(readOnly = true)
    public List<StockResponseDTO> list() {
        return stockRepository.findAll().stream().map(stockMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public StockResponseDTO findById(Integer id) {
        return stockMapper.toResponse(findStock(id));
    }

    @Transactional(readOnly = true)
    public List<StockResponseDTO> listLow() {
        return stockRepository.findLowStock().stream().map(stockMapper::toResponse).toList();
    }

    @Transactional
    public StockResponseDTO update(Integer id, StockRequestDTO dto) {
        Stock existing = findStock(id);
        Product product = findProduct(dto.productId());
        Stock updated = stockMapper.updatedEntity(existing, dto, product);
        return stockMapper.toResponse(stockRepository.save(updated));
    }

    @Transactional(readOnly = true)
    public List<StockMovementDTO> listMovements() {
        return stockMovementRepository.findAll().stream().map(stockMapper::toMovementResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<StockMovementDTO> listMovementsByProduct(Long productId) {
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
