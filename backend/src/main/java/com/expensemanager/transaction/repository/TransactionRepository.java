package com.expensemanager.transaction.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.expensemanager.transaction.entity.Transaction;

public interface TransactionRepository extends JpaRepository<Transaction, UUID> {
    
}
