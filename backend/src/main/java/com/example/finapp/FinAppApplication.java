package com.example.finapp;

import com.example.finapp.service.SeedService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class FinAppApplication {
  public static void main(String[] args) {
    SpringApplication.run(FinAppApplication.class, args);
  }

  @Bean
  CommandLineRunner seed(SeedService seedService) {
    return args -> seedService.run();
  }
}
