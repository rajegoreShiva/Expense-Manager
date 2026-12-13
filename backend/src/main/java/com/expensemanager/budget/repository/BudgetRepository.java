package com.expensemanager.budget.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.expensemanager.budget.entity.Budget;

public interface BudgetRepository extends JpaRepository<Budget, UUID> {
    
}
