package com.example.finapp;

import com.example.finapp.domain.dto.auth.LoginRequest;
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
public class AuthControllerTest {

  @Autowired MockMvc mvc;
  @Autowired ObjectMapper om;

  @Test
  void register_then_login_ok() throws Exception {
    var reg = new RegisterRequest("User A", "usera@local.test", "Password123!");
    mvc.perform(post("/api/auth/register")
        .contentType(MediaType.APPLICATION_JSON)
        .content(om.writeValueAsString(reg)))
      .andExpect(status().isOk());

    var login = new LoginRequest("usera@local.test", "Password123!");
    mvc.perform(post("/api/auth/login")
        .contentType(MediaType.APPLICATION_JSON)
        .content(om.writeValueAsString(login)))
      .andExpect(status().isOk());
  }
}
