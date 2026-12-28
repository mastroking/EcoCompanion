package com.example.EcoCompanion;

import com.example.EcoCompanion.config.EcoProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableConfigurationProperties(EcoProperties.class)
@EnableCaching
@EnableScheduling
public class EcoCompanionApplication {
  public static void main(String[] args) {
    SpringApplication.run(EcoCompanionApplication.class, args);
  }
}
