package com.example.system_erp.category.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.system_erp.category.entity.Category;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Integer> {

    List<Category> findByStatus(Boolean status);
    
}
