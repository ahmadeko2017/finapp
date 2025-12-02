package com.example.finapp.repository;

import com.example.finapp.domain.entity.MfaRecoveryCode;
import com.example.finapp.domain.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MfaRecoveryCodeRepository extends JpaRepository<MfaRecoveryCode, Long> {
  List<MfaRecoveryCode> findByUserAndUsedIsFalse(User user);
  void deleteByUser(User user);
}
