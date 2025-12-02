package com.example.finapp.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix="app.cors")
@Getter @Setter
public class AppCorsProps {
  private String allowedOrigins = "*"; //http://localhost:5173
}
