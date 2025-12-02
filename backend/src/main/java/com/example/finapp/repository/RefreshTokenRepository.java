package com.example.finapp.repository;

import com.example.finapp.domain.entity.RefreshToken;
import com.example.finapp.domain.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
  Optional<RefreshToken> findByJti(String jti);
  long deleteByUser(User user);
}
