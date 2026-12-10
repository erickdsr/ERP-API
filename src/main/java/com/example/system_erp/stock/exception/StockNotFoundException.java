package com.example.system_erp.stock.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class StockNotFoundException extends ResponseStatusException {

    public StockNotFoundException(Integer id) {
        super(HttpStatus.NOT_FOUND, "Stock not found with id: " + id);
    }
}
