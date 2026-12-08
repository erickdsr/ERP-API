package com.distribuidora.system_oficina.purchase.validator;

import com.distribuidora.system_oficina.purchase.entity.Purchase;
import com.distribuidora.system_oficina.purchase.enums.Status;
import com.distribuidora.system_oficina.purchase.exception.PurchaseBusinessRuleException;
import org.springframework.stereotype.Component;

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
