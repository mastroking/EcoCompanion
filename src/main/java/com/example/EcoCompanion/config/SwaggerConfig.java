package com.example.EcoCompanion.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Documentazione OpenAPI completa (voce 56). Disattivabile con SWAGGER_ENABLED=false. */
@Configuration
public class SwaggerConfig {

  @Bean
  public OpenAPI ecoCompanionOpenApi() {
    return new OpenAPI()
        .info(
            new Info()
                .title("EcoCompanion API")
                .version("1.0")
                .description(
                    "Punti ecologici, premi, gamification e contesto ambientale. "
                        + "Ogni endpoint e' disponibile sia come /api/... sia come /api/v1/... "
                        + "Gli errori hanno sempre la forma {timestamp, status, error, code, "
                        + "message} con code documentato in ErrorCode.")
                .contact(new Contact().name("EcoCompanion"))
                .license(new License().name("MIT")))
        .servers(List.of(new Server().url("/").description("Server corrente")))
        .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
        .components(
            new Components()
                .addSecuritySchemes(
                    "bearerAuth",
                    new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")
                        .description(
                            "Access token JWT (15 minuti) ottenuto da POST /api/auth/login")));
  }
}
