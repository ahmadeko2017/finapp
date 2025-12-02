package com.example.finapp.service;

import com.example.finapp.exception.ApiException;
import lombok.extern.slf4j.Slf4j; // Tambahan untuk logging
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Slf4j // Anotasi SLF4J Logger
public class LoginRateLimiterService {

    private static class Bucket {
        int count;
        long windowStart;
    }

    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

    private final int maxAttempts = 5;
    private final long windowMillis = 60_000L;

    public void checkLoginAllowed(String key) {
        long now = Instant.now().toEpochMilli();

        // Log INFO setiap kali pemeriksaan dilakukan
        log.debug("Checking rate limit for key: {}", key);

        Bucket b = buckets.computeIfAbsent(key, k -> {
            Bucket nb = new Bucket();
            nb.windowStart = now;
            nb.count = 0;
            log.info("Rate limit bucket created for key: {}", key);
            return nb;
        });

        synchronized (b) {
            if (now - b.windowStart > windowMillis) {
                // Log INFO/WARN saat window direset
                log.info("Rate limit window reset for key: {}. Previous count: {}", key, b.count);
                b.windowStart = now;
                b.count = 0;
            }

            if (b.count >= maxAttempts) {
                // Log WARN/ERROR saat rate limit dikenakan (kejadian keamanan)
                log.warn("RATE LIMIT EXCEEDED for key: {}. Attempts in window: {}", key, b.count);
                throw ApiException.tooManyRequests("RATE_LIMIT_LOGIN",
                        "Too many login attempts. Please try again later.");
            }

            b.count++;
            // Log DEBUG untuk menunjukkan peningkatan count
            log.debug("Key {} attempt count increased to {}", key, b.count);
        }
    }
}