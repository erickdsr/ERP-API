package com.example.system_erp.sale.validator;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Component;

import com.example.system_erp.sale.entity.Sale;
import com.example.system_erp.sale.enums.SaleStatus;
import com.example.system_erp.sale.exception.SaleBusinessRuleException;

@Component
public class SaleValidator {

    public void validateTotals(BigDecimal total, BigDecimal discount, List<BigDecimal> payments) {
        BigDecimal finalTotal = total.subtract(discount);
        if (finalTotal.compareTo(BigDecimal.ZERO) < 0) {
            throw new SaleBusinessRuleException("O desconto não pode exceder o total dos itens");
        }
        BigDecimal paidTotal = payments.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        if (paidTotal.compareTo(finalTotal) < 0) {
            throw new SaleBusinessRuleException("Os pagamentos não cobrem o total da venda");
        }
    }

    public void validateCanFinalize(Sale sale) {
        if (sale.getStatus() != SaleStatus.PENDENTE) {
            throw new SaleBusinessRuleException("Não é possível finalizar uma venda que não esteja pendente");
        }
    }

    public void validateCanCancel(Sale sale) {
        if (sale.getStatus() == SaleStatus.FINALIZADA) {
            throw new SaleBusinessRuleException("Não é possível cancelar uma venda finalizada");
        }
        if (sale.getStatus() == SaleStatus.CANCELADA) {
            throw new SaleBusinessRuleException("A venda já está cancelada");
        }
    }
}
