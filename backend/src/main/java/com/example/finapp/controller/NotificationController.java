package com.example.finapp.controller;

import com.example.finapp.security.UserPrincipal;
import com.example.finapp.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

  private final NotificationService notificationService;

  @GetMapping("/stream")
  public SseEmitter stream(@AuthenticationPrincipal UserPrincipal principal) {
    Long userId = principal.getId();
    return notificationService.createEmitter(userId);
  }
}
