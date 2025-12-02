package com.example.finapp.repository;

import com.example.finapp.domain.entity.Transaction;
import com.example.finapp.domain.entity.User;
import com.example.finapp.domain.enums.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
  Page<Transaction> findByUserAndCreatedAtBetween(User user, Instant from, Instant to, Pageable pageable);
  Page<Transaction> findByUserAndTypeAndCreatedAtBetween(User user, TransactionType type, Instant from, Instant to, Pageable pageable);
}
