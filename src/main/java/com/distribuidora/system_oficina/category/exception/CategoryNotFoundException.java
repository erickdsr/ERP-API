package com.distribuidora.system_oficina.category.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class CategoryNotFoundException extends ResponseStatusException {

    public CategoryNotFoundException(Integer id) {
        super(HttpStatus.NOT_FOUND, "Category not found with id: " + id);
    }
}
