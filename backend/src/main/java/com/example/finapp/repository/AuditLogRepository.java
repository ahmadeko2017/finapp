package com.example.finapp.repository;

import com.example.finapp.domain.entity.AuditLog;
import com.example.finapp.domain.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
  Page<AuditLog> findByActor(User actor, Pageable pageable);
}
