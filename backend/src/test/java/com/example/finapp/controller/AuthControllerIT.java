package com.example.finapp.controller;

import com.example.finapp.domain.dto.auth.RegisterRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthControllerIT {

  @Autowired
  MockMvc mockMvc;

  @Autowired
  ObjectMapper objectMapper;

  @Test
  void registerAndLoginWithoutMfaShouldSucceed() throws Exception {
    RegisterRequest req = new RegisterRequest("Test User", "testuser@example.com", "Password123!");
    mockMvc.perform(post("/api/auth/register")
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(req)))
      .andExpect(status().isOk());

    String loginJson = "{\"email\":\"testuser@example.com\",\"password\":\"Password123!\"}";

    mockMvc.perform(post("/api/auth/login")
        .contentType(MediaType.APPLICATION_JSON)
        .content(loginJson))
      .andExpect(status().isOk());
  }

  @Test
  void loginWithWrongPasswordShouldReturn401() throws Exception {
    RegisterRequest req = new RegisterRequest("Lock User", "lockuser@example.com", "Password123!");
    mockMvc.perform(post("/api/auth/register")
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(req)))
      .andExpect(status().isOk());

    String badLogin = "{\"email\":\"lockuser@example.com\",\"password\":\"WrongPass!\"}";

    mockMvc.perform(post("/api/auth/login")
        .contentType(MediaType.APPLICATION_JSON)
        .content(badLogin))
      .andExpect(status().isUnauthorized());
  }
}
