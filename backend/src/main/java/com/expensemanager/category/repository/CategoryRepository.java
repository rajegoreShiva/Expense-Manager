package com.expensemanager.category.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.expensemanager.category.entity.Category;

public interface CategoryRepository extends JpaRepository<Category, UUID> {

}
