package com.example.system_erp.purchase.validator;

import org.springframework.stereotype.Component;

import com.example.system_erp.purchase.entity.Purchase;
import com.example.system_erp.purchase.enums.Status;
import com.example.system_erp.purchase.exception.PurchaseBusinessRuleException;

@Component
public class PurchaseValidator {

    public void validateCanConfirm(Purchase purchase) {
        if (purchase.getStatus() != Status.PENDENTE) {
            throw new PurchaseBusinessRuleException("Purchase is not pending with id: " + purchase.getId());
        }
    }

    public void validateCanCancel(Purchase purchase) {
        if (purchase.getStatus() == Status.RECEBIDA) {
            throw new PurchaseBusinessRuleException(
                    "Cannot cancel received purchase with id: " + purchase.getId());
        }
        if (purchase.getStatus() == Status.CANCELADA) {
            throw new PurchaseBusinessRuleException("Purchase already canceled with id: " + purchase.getId());
        }
    }
}
