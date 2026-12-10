package com.example.system_erp.product.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class ProductRelatedEntityNotFoundException extends ResponseStatusException {

    public ProductRelatedEntityNotFoundException(String entityName, Integer id) {
        super(HttpStatus.NOT_FOUND, entityName + " not found with id: " + id);
    }
}
