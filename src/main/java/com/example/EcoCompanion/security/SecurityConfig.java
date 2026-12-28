package com.example.EcoCompanion.security;

import com.example.EcoCompanion.config.EcoProperties;
import com.example.EcoCompanion.repository.UtenteRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * Sicurezza HTTP: JWT stateless, header di sicurezza (voce 18), CORS esplicito (voce 19), ruoli
 * dal DB con area admin (voce 17), blocco account dopo tentativi falliti (voce 16).
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

  private final JwtAuthenticationFilter jwtAuthenticationFilter;
  private final RateLimitFilter rateLimitFilter;
  private final EcoProperties properties;

  public SecurityConfig(
      JwtAuthenticationFilter jwtAuthenticationFilter,
      RateLimitFilter rateLimitFilter,
      EcoProperties properties) {
    this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    this.rateLimitFilter = rateLimitFilter;
    this.properties = properties;
  }

  @Bean
  public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    http.csrf(csrf -> csrf.disable())
        .cors(cors -> cors.configurationSource(corsConfigurationSource()))
        .headers(
            headers ->
                headers
                    .contentSecurityPolicy(
                        csp ->
                            csp.policyDirectives(
                                "default-src 'self'; img-src 'self' data:; "
                                    + "style-src 'self' 'unsafe-inline'; script-src 'self'; "
                                    + "connect-src 'self'; frame-ancestors 'none'; "
                                    + "base-uri 'self'; form-action 'self'"))
                    .frameOptions(frame -> frame.deny())
                    .httpStrictTransportSecurity(
                        hsts -> hsts.includeSubDomains(true).maxAgeInSeconds(31536000))
                    .contentTypeOptions(contentType -> {})
                    .referrerPolicy(
                        referrer ->
                            referrer.policy(
                                ReferrerPolicyHeaderWriter.ReferrerPolicy
                                    .STRICT_ORIGIN_WHEN_CROSS_ORIGIN)))
        .authorizeHttpRequests(
            auth ->
                auth.requestMatchers(
                        "/",
                        "/index.html",
                        "/login",
                        "/login.html",
                        "/register",
                        "/register.html",
                        "/Register.html",
                        "/premi.html",
                        "/profilo.html",
                        "/dashboard.html",
                        "/classifica.html",
                        "/gamification.html",
                        "/partner.html",
                        "/admin.html",
                        "/offline.html",
                        "/manifest.webmanifest",
                        "/manifest.json",
                        "/sw.js",
                        "/service-worker.js",
                        "/favicon.ico",
                        "/icon.svg",
                        "/css/**",
                        "/CSS/**",
                        "/js/**",
                        "/images/**",
                        "/icons/**",
                        "/templates/**",
                        "/error",
                        "/api/auth/**",
                        "/api/v1/auth/**",
                        "/api/register",
                        "/api/v1/register",
                        "/actuator/health",
                        "/actuator/info",
                        "/v3/api-docs/**",
                        "/swagger-ui/**",
                        "/swagger-ui.html")
                    .permitAll()
                    .requestMatchers(
                        HttpMethod.GET,
                        "/api/premi",
                        "/api/v1/premi",
                        "/api/premi/cause",
                        "/api/v1/premi/cause",
                        "/api/premi/partner/**",
                        "/api/v1/premi/partner/**",
                        "/api/punti/classifica",
                        "/api/v1/punti/classifica",
                        "/api/eventi",
                        "/api/v1/eventi",
                        "/api/mappa/azioni",
                        "/api/v1/mappa/azioni")
                    .permitAll()
                    .requestMatchers("/api/admin/**", "/api/v1/admin/**")
                    .hasRole("ADMIN")
                    .anyRequest()
                    .authenticated())
        .exceptionHandling(
            exceptions ->
                exceptions
                    .authenticationEntryPoint(
                        (request, response, ex) ->
                            scriviErrore(
                                response,
                                HttpStatus.UNAUTHORIZED,
                                "NON_AUTENTICATO",
                                "Autenticazione richiesta"))
                    .accessDeniedHandler(
                        (request, response, ex) ->
                            scriviErrore(
                                response,
                                HttpStatus.FORBIDDEN,
                                "VIETATO",
                                "Permessi insufficienti")))
        .sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .addFilterBefore(rateLimitFilter, UsernamePasswordAuthenticationFilter.class)
        .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
    return http.build();
  }

  private void scriviErrore(
      jakarta.servlet.http.HttpServletResponse response,
      HttpStatus status,
      String code,
      String message)
      throws java.io.IOException {
    response.setStatus(status.value());
    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
    response.setCharacterEncoding("UTF-8");
    response
        .getWriter()
        .write(
            "{\"status\":"
                + status.value()
                + ",\"error\":\""
                + status.getReasonPhrase()
                + "\",\"code\":\""
                + code
                + "\",\"message\":\""
                + message
                + "\"}");
  }

  @Bean
  public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration configuration = new CorsConfiguration();
    List<String> origins = properties.getCors().getOrigins();
    configuration.setAllowedOrigins(
        origins == null || origins.isEmpty() ? List.of("http://localhost:8080") : origins);
    configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
    configuration.setAllowedHeaders(List.of("Authorization", "Content-Type", "X-Correlation-Id"));
    configuration.setExposedHeaders(List.of("X-Correlation-Id"));
    configuration.setAllowCredentials(false);
    configuration.setMaxAge(3600L);
    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", configuration);
    return source;
  }

  /**
   * Utenti dalla tabella Utente: password BCrypt, ruolo dal DB, account bloccato se il blocco
   * temporaneo e' ancora attivo.
   */
  @Bean
  public UserDetailsService userDetailsService(UtenteRepository utenteRepository) {
    return username ->
        utenteRepository
            .findByUsername(username)
            .map(
                utente ->
                    User.withUsername(utente.getUsername())
                        .password(utente.getPasswordHash())
                        .roles(utente.getRuolo().name())
                        .accountLocked(
                            utente.getBloccatoFinoA() != null
                                && utente.getBloccatoFinoA().isAfter(LocalDateTime.now()))
                        .build())
            .orElseThrow(() -> new UsernameNotFoundException("Utente non trovato: " + username));
  }

  @Bean
  public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }

  @Bean
  public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration)
      throws Exception {
    return configuration.getAuthenticationManager();
  }
}
