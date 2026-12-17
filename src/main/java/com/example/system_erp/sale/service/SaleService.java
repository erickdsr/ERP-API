package com.example.system_erp.sale.service;

import java.util.Comparator;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.system_erp.client.entity.Client;
import com.example.system_erp.client.repository.ClientRepository;
import com.example.system_erp.employee.entity.Employee;
import com.example.system_erp.employee.repository.EmployeeRepository;
import com.example.system_erp.paymentMethod.entity.PaymentMethod;
import com.example.system_erp.paymentMethod.repository.PaymentMethodRepository;
import com.example.system_erp.product.entity.Product;
import com.example.system_erp.product.repository.ProductRepository;
import com.example.system_erp.sale.dto.SalePayment;
import com.example.system_erp.sale.dto.SaleRequest;
import com.example.system_erp.sale.dto.SaleResponse;
import com.example.system_erp.sale.entity.Sale;
import com.example.system_erp.sale.entity.SaleItem;
import com.example.system_erp.sale.entity.SalePayments;
import com.example.system_erp.sale.enums.SaleStatus;
import com.example.system_erp.sale.exception.SaleBusinessRuleException;
import com.example.system_erp.sale.exception.SaleNotFoundException;
import com.example.system_erp.sale.exception.SaleRelatedEntityNotFoundException;
import com.example.system_erp.sale.mapper.SaleMapper;
import com.example.system_erp.sale.repository.SaleRepository;
import com.example.system_erp.sale.validator.SaleValidator;
import com.example.system_erp.stock.enums.StockMovementType;
import com.example.system_erp.stock.service.StockService;

@Service
@RequiredArgsConstructor
public class SaleService {

    private final SaleRepository saleRepository;
    private final ClientRepository clientRepository;
    private final EmployeeRepository employeeRepository;
    private final ProductRepository productRepository;
    private final PaymentMethodRepository paymentMethodRepository;
    private final StockService stockService;
    private final SaleMapper saleMapper;
    private final SaleValidator saleValidator;

    @Transactional
    public SaleResponse create(SaleRequest dto, Integer actorId) {
        Client client = clientRepository.findById(dto.clientId())
                .filter(record -> Boolean.TRUE.equals(record.getStatus()))
                .orElseThrow(() -> new SaleRelatedEntityNotFoundException("Cliente", dto.clientId()));
        Employee employee = employeeRepository.findById(actorId)
                .orElseThrow(() -> new SaleRelatedEntityNotFoundException("Funcionário", actorId));
        Sale sale = saleMapper.toEntity(dto, client, employee);
        List<SaleItem> items = new ArrayList<>();
        List<SalePayments> payments = new ArrayList<>();
        BigDecimal itemsTotal = BigDecimal.ZERO;

        for (com.example.system_erp.sale.dto.SaleItem itemDto : dto.items()) {
            Product product = productRepository.findById(itemDto.productId())
                    .filter(Product::isActive)
                    .orElseThrow(() -> new SaleRelatedEntityNotFoundException("Produto", itemDto.productId()));
            SaleItem saleItem = saleMapper.toItemEntity(sale, product, itemDto);
            if (saleItem.getSubtotal().signum() < 0) {
                throw new SaleBusinessRuleException(
                        "Item discount exceeds the item amount");
            }
            items.add(saleItem);
            itemsTotal = itemsTotal.add(saleItem.getSubtotal());
        }

        for (SalePayment payment : dto.payments()) {
            PaymentMethod method = paymentMethodRepository.findById(payment.paymentMethodId())
                    .orElseThrow(() -> new SaleRelatedEntityNotFoundException("Método de pagamento", payment.paymentMethodId()));
            payments.add(saleMapper.toPaymentEntity(sale, method, payment));
        }

        saleValidator.validateTotals(itemsTotal, sale.getDiscount(), payments.stream().map(SalePayments::getAmount).toList());
        sale.setTotal(itemsTotal.subtract(sale.getDiscount()));
        sale.setItems(items);
        sale.setPayments(payments);
        return saleMapper.toResponse(saleRepository.save(sale));
    }

    @Transactional(readOnly = true)
    public Page<SaleResponse> list(Pageable pageable) {
        return saleRepository.findAll(pageable).map(saleMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public SaleResponse findById(Integer id) {
        return saleMapper.toResponse(findSale(id));
    }

    @Transactional
    public SaleResponse finalize(Integer id, Integer actorId) {
        Sale sale = saleRepository.findLockedById(id)
                .orElseThrow(() -> new SaleNotFoundException(id));
        saleValidator.validateCanFinalize(sale);
        clientRepository.findLockedByIdAndStatusTrue(sale.getClient().getId())
                .orElseThrow(() -> new SaleBusinessRuleException("Inactive client"));

        var items = sale.getItems().stream()
                .sorted(Comparator.comparing(i -> i.getProduct().getId())).toList();
        var productIds = items.stream().map(i -> i.getProduct().getId()).distinct().toList();
        if (!productIds.isEmpty()
                && productRepository.findByIdInAndActiveTrueOrderByIdAsc(productIds).size() != productIds.size()) {
            throw new SaleBusinessRuleException("Inactive product");
        }

        for (SaleItem item : items) {
            stockService.registerMovement(item.getProduct(), employeeRepository.getReferenceById(actorId),
                    StockMovementType.SAIDA, item.getQuantity(), "Venda #" + sale.getId());
        }
        sale.setStatus(SaleStatus.FINALIZADA);
        return saleMapper.toResponse(saleRepository.save(sale));
    }

    @Transactional
    public SaleResponse cancel(Integer id) {
        Sale sale = saleRepository.findLockedById(id)
                .orElseThrow(() -> new SaleNotFoundException(id));
        saleValidator.validateCanCancel(sale);
        sale.setStatus(SaleStatus.CANCELADA);
        return saleMapper.toResponse(saleRepository.save(sale));
    }

    private Sale findSale(Integer id) {
        return saleRepository.findById(id).orElseThrow(() -> new SaleNotFoundException(id));
    }
}
