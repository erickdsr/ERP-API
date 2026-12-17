package com.example.system_erp.stock.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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

import com.example.system_erp.employee.repository.EmployeeRepository;
import com.example.system_erp.purchase.entity.Purchase;
import com.example.system_erp.stock.exception.StockBusinessRuleException;

@Service
@RequiredArgsConstructor
public class StockService {

    private final EmployeeRepository employeeRepository;
    private final StockRepository stockRepository;
    private final StockMovementRepository stockMovementRepository;
    private final ProductRepository productRepository;
    private final StockMapper stockMapper;
    private final StockValidator stockValidator;

    @Transactional
    public StockResponse create(StockRequest dto, Integer actorId) {
        Product product = findProduct(dto.productId());
        Stock stock = stockRepository.save(stockMapper.toEntity(dto, product));
        if (dto.quantity() > 0) {
            registerMovement(product, employeeRepository.getReferenceById(actorId),
                    StockMovementType.ENTRADA, dto.quantity(), "Saldo inicial");
        }
        return stockMapper.toResponse(stock);
    }

    @Transactional(readOnly = true)
    public Page<StockResponse> list(Pageable pageable) {
        return stockRepository.findAll(pageable).map(stockMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public StockResponse findById(Integer id) {
        return stockMapper.toResponse(findStock(id));
    }

    @Transactional(readOnly = true)
    public Page<StockResponse> listLow(Pageable pageable) {
        return stockRepository.findLowStock(pageable).map(stockMapper::toResponse);
    }

    @Transactional
    public StockResponse update(Integer id, StockRequest dto) {
        Stock existing = stockRepository.findLockedById(id)
                .orElseThrow(() -> new StockNotFoundException(id));
        if (!existing.getProduct().getId().equals(dto.productId())
                || !existing.getQuantity().equals(dto.quantity())) {
            throw new StockBusinessRuleException("Cannot replace product or edit balance directly");
        }
        Stock updated = stockMapper.updatedEntity(existing, dto);
        return stockMapper.toResponse(stockRepository.save(updated));
    }

    @Transactional(readOnly = true)
    public Page<com.example.system_erp.stock.dto.StockMovement> listMovements(Pageable pageable) {
        return stockMovementRepository.findAll(pageable).map(stockMapper::toMovementResponse);
    }

    @Transactional(readOnly = true)
    public Page<com.example.system_erp.stock.dto.StockMovement> listMovementsByProduct(Long productId, Pageable pageable) {
        return stockMovementRepository.findByProductId(productId, pageable).map(stockMapper::toMovementResponse);
    }

    @Transactional
    public void registerMovement(
            Product product,
            Employee employee,
            StockMovementType type,
            Integer quantity,
            String reason) {
        registerMovement(product, employee, type, quantity, reason, null);
    }

    @Transactional
    public void registerMovement(Product product, Employee employee, StockMovementType type,
                                 Integer quantity, String reason, Purchase purchase) {
        Stock stock = stockRepository.findByProduct(product)
                .orElseThrow(() -> new StockForProductNotFoundException(product.getId()));
        stockValidator.validateMovement(stock, type, quantity);

        int previousBalance = stock.getQuantity();
        switch (type) {
            case ENTRADA -> stock.setQuantity(Math.addExact(previousBalance, quantity));
            case SAIDA -> stock.setQuantity(previousBalance - quantity);
            case AJUSTE -> stock.setQuantity(quantity);
        }

        int currentBalance = stock.getQuantity();
        stockRepository.save(stock);
        StockMovement movement = stockMapper.toMovementEntity(
                product, employee, type, quantity, reason, previousBalance, currentBalance);
        movement.setPurchase(purchase);
        stockMovementRepository.save(movement);
    }

    private Stock findStock(Integer id) {
        return stockRepository.findById(id).orElseThrow(() -> new StockNotFoundException(id));
    }

    private Product findProduct(Long id) {
        return productRepository.findById(id).filter(Product::isActive).orElseThrow(() -> new ProductNotFoundException(id));
    }
}
