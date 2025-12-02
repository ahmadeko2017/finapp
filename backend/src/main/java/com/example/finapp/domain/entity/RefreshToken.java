package com.example.finapp.domain.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name="refresh_tokens", indexes = {
  @Index(name="idx_rt_user", columnList="user_id"),
  @Index(name="idx_rt_jti", columnList="jti", unique=true)
})
@Getter @Setter
public class RefreshToken {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(optional=false)
  @JoinColumn(name="user_id", nullable=false)
  private User user;

  @Column(nullable=false, unique=true, length=64)
  private String jti;

  @Column(nullable=false, length=512)
  private String tokenHash;

  @Column(nullable=false, name="expires_at")
  private Instant expiresAt;

  @Column(name="revoked_at")
  private Instant revokedAt;

  @CreationTimestamp
  @Column(name="created_at", nullable=false, updatable=false)
  private Instant createdAt;

  public boolean isRevoked() { return revokedAt != null; }
}
