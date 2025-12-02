package com.example.finapp.config;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import jakarta.servlet.Filter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Configuration
public class RateLimitConfig {

  private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

  private Bucket newBucket() {
    Bandwidth limit = Bandwidth.classic(10, Refill.intervally(10, Duration.ofMinutes(1)));
    return Bucket.builder().addLimit(limit).build();
  }

  @Bean
  public Filter loginRateLimitFilter() {
    return (req, res, chain) -> {
      var request = (jakarta.servlet.http.HttpServletRequest) req;
      var response = (jakarta.servlet.http.HttpServletResponse) res;
      if (request.getRequestURI().equals("/api/auth/login") && request.getMethod().equalsIgnoreCase("POST")) {
        String ip = request.getRemoteAddr();
        Bucket b = buckets.computeIfAbsent(ip, k -> newBucket());
        if (b.tryConsume(1)) {
          chain.doFilter(req, res);
        } else {
          response.setStatus(429);
          response.setContentType("application/json");
          response.getWriter().write("{\"code\":\"RATE_LIMIT\",\"message\":\"Too many login attempts\"}");
        }
        return;
      }
      chain.doFilter(req, res);
    };
  }
}
