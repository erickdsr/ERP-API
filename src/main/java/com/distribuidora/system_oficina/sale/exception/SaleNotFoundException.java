package com.distribuidora.system_oficina.sale.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class SaleNotFoundException extends ResponseStatusException {
    public SaleNotFoundException(Integer id) {
        super(HttpStatus.NOT_FOUND, "Venda não encontrada com id: " + id);
    }
}
