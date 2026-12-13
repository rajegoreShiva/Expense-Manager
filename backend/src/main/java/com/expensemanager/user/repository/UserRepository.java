package com.expensemanager.user.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.expensemanager.user.entity.User;

public interface UserRepository extends JpaRepository<User, UUID> {
    
   Optional<User> findByEmail(String email);
}
