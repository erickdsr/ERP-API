package com.example.system_erp.category.exception;

import java.util.Map;

import com.example.system_erp.config.ResourceInUseException;

public class CategoryInUseException extends ResourceInUseException {

    private final Integer categoryId;
    private final long linkedProducts;

    public CategoryInUseException(Integer categoryId, long linkedProducts) {
        super(
                "CATEGORY_IN_USE",
                "CATEGORY",
                "A categoria possui produtos vinculados.",
                Map.of("products", linkedProducts, "categoryId", categoryId));
        this.categoryId = categoryId;
        this.linkedProducts = linkedProducts;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public long getLinkedProducts() {
        return linkedProducts;
    }
}
