package com.example.finapp.repository;

import com.example.finapp.domain.entity.User;
import com.example.finapp.domain.entity.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WalletRepository extends JpaRepository<Wallet, Long> {
  Optional<Wallet> findByUser(User user);
}
