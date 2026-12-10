package com.example.system_erp.sale.mapper;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Component;

import com.example.system_erp.client.entity.Client;
import com.example.system_erp.employee.entity.Employee;
import com.example.system_erp.paymentMethod.entity.PaymentMethod;
import com.example.system_erp.product.entity.Product;
import com.example.system_erp.sale.dto.SalePayment;
import com.example.system_erp.sale.dto.SaleRequest;
import com.example.system_erp.sale.dto.SaleResponse;
import com.example.system_erp.sale.entity.Sale;
import com.example.system_erp.sale.entity.SaleItem;
import com.example.system_erp.sale.entity.SalePayments;
import com.example.system_erp.sale.enums.SaleStatus;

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
            com.example.system_erp.sale.dto.SaleItem dto) {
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
        List<com.example.system_erp.sale.dto.SaleItem> items = sale.getItems() == null ? List.of() : sale.getItems().stream()
                .map(item -> com.example.system_erp.sale.dto.SaleItem.builder()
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
