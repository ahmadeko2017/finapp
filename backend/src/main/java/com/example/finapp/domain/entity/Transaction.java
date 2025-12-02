package com.example.finapp.domain.entity;

import com.example.finapp.domain.enums.TransactionType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name="transactions",
  indexes = @Index(name="idx_trx_user_created", columnList="user_id,created_at"))
@Getter @Setter
public class Transaction {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(optional=false)
  @JoinColumn(name="user_id", nullable=false)
  private User user;

  @Enumerated(EnumType.STRING)
  @Column(nullable=false)
  private TransactionType type;

  @Column(nullable=false, precision=19, scale=2)
  private BigDecimal amount;

  @Column(nullable=false, precision=19, scale=2, name="balance_after")
  private BigDecimal balanceAfter;

  @Column(name = "counterparty_id")
  private Long counterpartyId;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "counterparty_id", insertable = false, updatable = false)
  private User counterparty;

  @CreationTimestamp
  @Column(name="created_at", nullable=false, updatable=false)
  private Instant createdAt;
}
