package com.distribuidora.system_oficina.sale.service;

import com.distribuidora.system_oficina.client.entity.Client;
import com.distribuidora.system_oficina.client.repository.ClientRepository;
import com.distribuidora.system_oficina.employee.entity.Employee;
import com.distribuidora.system_oficina.employee.repository.EmployeeRepository;
import com.distribuidora.system_oficina.paymentMethod.entity.PaymentMethod;
import com.distribuidora.system_oficina.paymentMethod.repository.PaymentMethodRepository;
import com.distribuidora.system_oficina.product.entity.Product;
import com.distribuidora.system_oficina.product.repository.ProductRepository;
import com.distribuidora.system_oficina.sale.dto.SaleItemDTO;
import com.distribuidora.system_oficina.sale.dto.SalePaymentDTO;
import com.distribuidora.system_oficina.sale.dto.SaleRequestDTO;
import com.distribuidora.system_oficina.sale.dto.SaleResponseDTO;
import com.distribuidora.system_oficina.sale.entity.Sale;
import com.distribuidora.system_oficina.sale.entity.SaleItem;
import com.distribuidora.system_oficina.sale.entity.SalePayments;
import com.distribuidora.system_oficina.sale.enums.SaleStatus;
import com.distribuidora.system_oficina.sale.exception.SaleNotFoundException;
import com.distribuidora.system_oficina.sale.exception.SaleRelatedEntityNotFoundException;
import com.distribuidora.system_oficina.sale.mapper.SaleMapper;
import com.distribuidora.system_oficina.sale.repository.SaleRepository;
import com.distribuidora.system_oficina.sale.validator.SaleValidator;
import com.distribuidora.system_oficina.stock.enums.StockMovementType;
import com.distribuidora.system_oficina.stock.service.StockService;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    public SaleResponseDTO create(SaleRequestDTO dto) {
        Client client = clientRepository.findById(dto.clientId())
                .orElseThrow(() -> new SaleRelatedEntityNotFoundException("Cliente", dto.clientId()));
        Employee employee = employeeRepository.findById(dto.employeeId())
                .orElseThrow(() -> new SaleRelatedEntityNotFoundException("Funcionário", dto.employeeId()));
        Sale sale = saleMapper.toEntity(dto, client, employee);
        List<SaleItem> items = new ArrayList<>();
        List<SalePayments> payments = new ArrayList<>();
        BigDecimal itemsTotal = BigDecimal.ZERO;

        for (SaleItemDTO itemDTO : dto.items()) {
            Product product = productRepository.findById(itemDTO.productId())
                    .orElseThrow(() -> new SaleRelatedEntityNotFoundException("Produto", itemDTO.productId()));
            SaleItem item = saleMapper.toItemEntity(sale, product, itemDTO);
            items.add(item);
            itemsTotal = itemsTotal.add(item.getSubtotal());
        }

        for (SalePaymentDTO paymentDTO : dto.payments()) {
            PaymentMethod method = paymentMethodRepository.findById(paymentDTO.paymentMethodId())
                    .orElseThrow(() -> new SaleRelatedEntityNotFoundException("Método de pagamento", paymentDTO.paymentMethodId()));
            payments.add(saleMapper.toPaymentEntity(sale, method, paymentDTO));
        }

        saleValidator.validateTotals(itemsTotal, sale.getDiscount(), payments.stream().map(SalePayments::getAmount).toList());
        sale.setTotal(itemsTotal.subtract(sale.getDiscount()));
        sale.setItems(items);
        sale.setPayments(payments);
        return saleMapper.toResponse(saleRepository.save(sale));
    }

    @Transactional(readOnly = true)
    public List<SaleResponseDTO> list() {
        return saleRepository.findAll().stream().map(saleMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public SaleResponseDTO findById(Integer id) {
        return saleMapper.toResponse(findSale(id));
    }

    @Transactional
    public SaleResponseDTO finalize(Integer id) {
        Sale sale = findSale(id);
        saleValidator.validateCanFinalize(sale);
        if (sale.getItems() != null) {
            for (SaleItem item : sale.getItems()) {
                stockService.registerMovement(item.getProduct(), sale.getEmployee(), StockMovementType.SAIDA,
                        item.getQuantity(), "Venda #" + sale.getId());
            }
        }
        sale.setStatus(SaleStatus.FINALIZADA);
        return saleMapper.toResponse(saleRepository.save(sale));
    }

    @Transactional
    public SaleResponseDTO cancel(Integer id) {
        Sale sale = findSale(id);
        saleValidator.validateCanCancel(sale);
        sale.setStatus(SaleStatus.CANCELADA);
        return saleMapper.toResponse(saleRepository.save(sale));
    }

    private Sale findSale(Integer id) {
        return saleRepository.findById(id).orElseThrow(() -> new SaleNotFoundException(id));
    }
}
