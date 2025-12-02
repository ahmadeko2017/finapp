package com.example.finapp.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix="app.rbac")
@Getter @Setter
public class RbacConfig {
  private boolean enabled = true;
}
