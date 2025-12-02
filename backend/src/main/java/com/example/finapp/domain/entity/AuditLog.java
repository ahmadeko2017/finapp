package com.example.finapp.domain.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name="audit_logs",
  indexes = @Index(name="idx_audit_actor_created", columnList="actor_id,created_at"))
@Getter @Setter
public class AuditLog {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(optional=false)
  @JoinColumn(name="actor_id", nullable=false)
  private User actor;

  @Column(nullable=false)
  private String action;

  @Column(name="target_id")
  private Long targetId;

  @Column(columnDefinition="json", name="metadata_json")
  private String metadataJson;

  @CreationTimestamp
  @Column(name="created_at", nullable=false, updatable=false)
  private Instant createdAt;
}
