package com.example.finapp.service;

import com.example.finapp.domain.dto.notification.NotificationDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
@Slf4j
public class NotificationService {

    // Registry SSE per userId
    private final Map<Long, List<SseEmitter>> emitters = new ConcurrentHashMap<>();

    public SseEmitter createEmitter(Long userId) {
        // 0L = no timeout (bisa diatur sesuai kebutuhan)
        SseEmitter emitter = new SseEmitter(0L);

        // Log INFO saat Emitter baru dibuat
        log.info("Creating new SSE emitter for User ID {}", userId);

        emitters.computeIfAbsent(userId, k -> new CopyOnWriteArrayList<>()).add(emitter);

        emitter.onCompletion(() -> {
            log.info("SSE emitter completed for User ID {}", userId);
            removeEmitter(userId, emitter);
        });

        emitter.onTimeout(() -> {
            log.warn("SSE emitter timed out for User ID {}", userId);
            emitter.complete();
            removeEmitter(userId, emitter);
        });

        emitter.onError(e -> {
            String msg = e.getMessage();
            if (msg != null && msg.toLowerCase().contains("broken pipe")) {
                log.debug("SSE client disconnected (broken pipe) for user {}", userId);
                emitter.complete();
            } else {
                log.warn("SSE error for user {}: {}", userId, msg);
                emitter.completeWithError(e);
            }
            removeEmitter(userId, emitter);
        });

        // kirim event awal (handshake)
        try {
            emitter.send(SseEmitter.event()
                    .name("INIT")
                    .data(new NotificationDto("INIT", "notification-stream-connected", Instant.now())));
            log.debug("INIT event sent successfully to User ID {}", userId);
        } catch (IOException e) {
            log.warn("Unable to send INIT event for user {}: {}", userId, e.getMessage());
            // Jika INIT gagal, hapus emitter
            removeEmitter(userId, emitter);
        }

        return emitter;
    }

    private void removeEmitter(Long userId, SseEmitter emitter) {
        List<SseEmitter> list = emitters.get(userId);
        if (list != null) {
            // Log DEBUG sebelum penghapusan
            log.debug("Removing SSE emitter for User ID {}", userId);
            list.remove(emitter);
            if (list.isEmpty()) {
                emitters.remove(userId);
                log.info("All SSE emitters for User ID {} closed. Removing entry.", userId);
            }
        }
    }

    public void notifyUser(Long userId, String type, String message) {
        NotificationDto dto = new NotificationDto(type, message, Instant.now());
        sendToUser(userId, dto);
    }

    public void sendToUser(Long userId, NotificationDto dto) {
        List<SseEmitter> list = emitters.get(userId);
        if (list == null || list.isEmpty()) {
            log.debug("No active SSE emitters for user {}, skipping notification {}", userId, dto.type());
            return;
        }

        log.info("Sending notification '{}' to {} active emitters for User ID {}", dto.type(), list.size(), userId);

        List<SseEmitter> dead = new CopyOnWriteArrayList<>();
        for (SseEmitter emitter : list) {
            try {
                emitter.send(SseEmitter.event()
                        .name("NOTIFICATION")
                        .data(dto));
            } catch (IOException e) {
                // Log WARN/ERROR karena pengiriman gagal
                log.warn("Failed to send notification to User ID {}. Marking emitter for removal. Error: {}", userId, e.getMessage());
                try {
                    String msg = e.getMessage();
                    if (msg != null && msg.toLowerCase().contains("broken pipe")) {
                        emitter.complete();
                    } else {
                        emitter.completeWithError(e);
                    }
                } catch (IllegalStateException ignored) {
                    // emitter sudah dalam proses complete
                }
                dead.add(emitter);
            }
        }

        if (!dead.isEmpty()) {
            log.warn("Cleaning up {} dead SSE emitters for User ID {}", dead.size(), userId);
            dead.forEach(emitter -> {
                try {
                    emitter.complete();
                } catch (IllegalStateException ignored) {
                    // emitter sudah closed
                }
            });
            list.removeAll(dead);
            if (list.isEmpty()) {
                emitters.remove(userId);
                log.info("Final emitter removed for User ID {} after cleanup.", userId);
            }
        }
    }
}
