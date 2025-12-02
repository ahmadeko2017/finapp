package com.example.finapp.domain.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name="wallets")
@Getter @Setter
public class Wallet {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @OneToOne(optional=false)
  @JoinColumn(name="user_id", nullable=false, unique=true)
  private User user;

  @Column(nullable=false, precision=19, scale=2)
  private BigDecimal balance = BigDecimal.ZERO;

  @Version
  private Long version;

  @UpdateTimestamp
  @Column(name="updated_at")
  private Instant updatedAt;
}
