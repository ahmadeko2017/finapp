package com.example.finapp.service;

import com.example.finapp.domain.entity.AuditLog;
import com.example.finapp.domain.entity.User;
import com.example.finapp.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j; // Tambahan untuk logging
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j // Anotasi SLF4J Logger
public class AuditLogService {
    private final AuditLogRepository repo;

    public AuditLog log(User actor, String action, Long targetId, String metadataJson) {
        // Log WARN/INFO karena ini adalah log AUDIT yang penting, tidak hanya DEBUG
        log.warn("AUDIT LOG: Actor ID {} executed action '{}' on Target ID {}. Metadata: {}",
                actor.getId(), action, targetId, metadataJson);

        AuditLog a = new AuditLog();
        a.setActor(actor);
        a.setAction(action);
        a.setTargetId(targetId);
        a.setMetadataJson(metadataJson);
        return repo.save(a);
    }

    public Page<AuditLog> list(Pageable pageable) {
        log.info("Listing audit logs. Page: {}, Size: {}", pageable.getPageNumber(), pageable.getPageSize());
        return repo.findAll(pageable);
    }
}