package com.distribuidora.system_oficina.sale.mapper;

import com.distribuidora.system_oficina.client.entity.Client;
import com.distribuidora.system_oficina.employee.entity.Employee;
import com.distribuidora.system_oficina.paymentMethod.entity.PaymentMethod;
import com.distribuidora.system_oficina.product.entity.Product;
import com.distribuidora.system_oficina.sale.dto.SalePayment;
import com.distribuidora.system_oficina.sale.dto.SaleRequest;
import com.distribuidora.system_oficina.sale.dto.SaleResponse;
import com.distribuidora.system_oficina.sale.entity.Sale;
import com.distribuidora.system_oficina.sale.entity.SaleItem;
import com.distribuidora.system_oficina.sale.entity.SalePayments;
import com.distribuidora.system_oficina.sale.enums.SaleStatus;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class SaleMapper {

    public Sale toEntity(SaleRequest dto, Client client, Employee employee) {
        Sale sale = new Sale();
        sale.setClient(client);
        sale.setEmployee(employee);
        sale.setDiscount(dto.discount() == null ? BigDecimal.ZERO : dto.discount());
        sale.setNotes(trimToNull(dto.notes()));
        sale.setStatus(SaleStatus.PENDENTE);
        sale.setTotal(BigDecimal.ZERO);
        return sale;
    }

    public SaleItem toItemEntity(
            Sale sale,
            Product product,
            com.distribuidora.system_oficina.sale.dto.SaleItem dto) {
        BigDecimal discount = dto.discount() == null ? BigDecimal.ZERO : dto.discount();
        BigDecimal unitPrice = product.getSalePrice();
        BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(dto.quantity())).subtract(discount);
        SaleItem item = new SaleItem();
        item.setSale(sale);
        item.setProduct(product);
        item.setQuantity(dto.quantity());
        item.setUnitPrice(unitPrice);
        item.setDiscount(discount);
        item.setSubtotal(subtotal);
        return item;
    }

    public SalePayments toPaymentEntity(Sale sale, PaymentMethod method, SalePayment dto) {
        SalePayments payment = new SalePayments();
        payment.setSale(sale);
        payment.setPaymentMethod(method);
        payment.setAmount(dto.amount());
        return payment;
    }

    public SaleResponse toResponse(Sale sale) {
        List<com.distribuidora.system_oficina.sale.dto.SaleItem> items = sale.getItems() == null ? List.of() : sale.getItems().stream()
                .map(item -> com.distribuidora.system_oficina.sale.dto.SaleItem.builder()
                        .productId(item.getProduct() == null ? null : item.getProduct().getId())
                        .quantity(item.getQuantity())
                        .unitPrice(item.getUnitPrice())
                        .discount(item.getDiscount())
                        .subtotal(item.getSubtotal())
                        .build())
                .toList();
        List<SalePayment> payments = sale.getPayments() == null ? List.of() : sale.getPayments().stream()
                .map(payment -> SalePayment.builder()
                        .paymentMethodId(payment.getPaymentMethod() == null ? null : payment.getPaymentMethod().getId())
                        .amount(payment.getAmount())
                        .build())
                .toList();
        return SaleResponse.builder()
                .id(sale.getId())
                .clientId(sale.getClient() == null ? null : sale.getClient().getId())
                .clientName(sale.getClient() == null ? null : sale.getClient().getName())
                .employeeId(sale.getEmployee() == null ? null : sale.getEmployee().getId())
                .employeeName(sale.getEmployee() == null ? null : sale.getEmployee().getName())
                .total(sale.getTotal())
                .discount(sale.getDiscount())
                .status(sale.getStatus())
                .notes(sale.getNotes())
                .createdAt(sale.getCreatedAt())
                .updatedAt(sale.getUpdatedAt())
                .items(items)
                .payments(payments)
                .build();
    }

    private String trimToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
