package com.example.EcoCompanion.controller;

import com.example.EcoCompanion.DTO.AuthDTO.AuthResponse;
import com.example.EcoCompanion.DTO.AuthDTO.EmailRequest;
import com.example.EcoCompanion.DTO.AuthDTO.LoginRequest;
import com.example.EcoCompanion.DTO.AuthDTO.LogoutRequest;
import com.example.EcoCompanion.DTO.AuthDTO.PasswordDimenticataRequest;
import com.example.EcoCompanion.DTO.AuthDTO.PasswordResetRequest;
import com.example.EcoCompanion.DTO.AuthDTO.RefreshRequest;
import com.example.EcoCompanion.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Autenticazione (voci 11-14): login JSON o form, refresh con rotazione, logout con blacklist,
 * recupero password e verifica email.
 */
@RestController
@RequestMapping({"/api/auth", "/api/v1/auth"})
@Tag(name = "Autenticazione", description = "Login, refresh token, logout, password ed email")
public class AuthController {

  private final AuthService authService;

  public AuthController(AuthService authService) {
    this.authService = authService;
  }

  @Operation(
      summary = "Login",
      description =
          "Restituisce access token JWT (15 minuti) e refresh token. Esempio: "
              + "{\"username\":\"demo\",\"password\":\"la-tua-password\"}")
  @PostMapping(value = "/login", consumes = MediaType.APPLICATION_JSON_VALUE)
  public AuthResponse loginJson(@Valid @RequestBody LoginRequest richiesta) {
    return authService.login(richiesta.username(), richiesta.password());
  }

  /** Compatibilita' con il vecchio form di login. */
  @PostMapping(
      value = "/login",
      consumes = {MediaType.APPLICATION_FORM_URLENCODED_VALUE, MediaType.MULTIPART_FORM_DATA_VALUE})
  public AuthResponse loginForm(
      @RequestParam String username, @RequestParam String password) {
    return authService.login(username, password);
  }

  @Operation(summary = "Rinnova i token", description = "Il refresh usato viene revocato (rotazione)")
  @PostMapping("/refresh")
  public AuthResponse refresh(@Valid @RequestBody RefreshRequest richiesta) {
    return authService.refresh(richiesta.refreshToken());
  }

  @Operation(summary = "Logout", description = "Access token in blacklist e refresh revocato")
  @PostMapping("/logout")
  public ResponseEntity<Void> logout(
      Principal principal,
      @RequestHeader(value = "Authorization", required = false) String authorization,
      @RequestBody(required = false) LogoutRequest richiesta) {
    String accessToken =
        authorization != null && authorization.startsWith("Bearer ")
            ? authorization.substring(7).trim()
            : null;
    String refreshToken = richiesta == null ? null : richiesta.refreshToken();
    authService.logout(principal == null ? null : principal.getName(), accessToken, refreshToken);
    return ResponseEntity.noContent().build();
  }

  @Operation(
      summary = "Password dimenticata",
      description = "Invia un link di reset via email; risposta sempre positiva")
  @PostMapping("/password/dimenticata")
  public Map<String, String> passwordDimenticata(
      @Valid @RequestBody PasswordDimenticataRequest richiesta) {
    authService.passwordDimenticata(richiesta.email());
    return Map.of(
        "message",
        "Se l'email è registrata, riceverai un link per reimpostare la password");
  }

  @Operation(summary = "Reimposta la password con il token ricevuto via email")
  @PostMapping("/password/reset")
  public Map<String, String> passwordReset(@Valid @RequestBody PasswordResetRequest richiesta) {
    authService.resetPassword(richiesta.token(), richiesta.nuovaPassword());
    return Map.of("message", "Password reimpostata, ora puoi accedere");
  }

  @Operation(summary = "Verifica email con il token ricevuto via email")
  @GetMapping("/email/verifica")
  public Map<String, String> verificaEmail(@RequestParam String token) {
    authService.verificaEmail(token);
    return Map.of("message", "Email verificata con successo");
  }

  @Operation(summary = "Reinvia il link di verifica email; risposta sempre positiva")
  @PostMapping("/email/reinvia")
  public Map<String, String> reinviaVerifica(@Valid @RequestBody EmailRequest richiesta) {
    authService.reinviaVerificaEmail(richiesta.email());
    return Map.of(
        "message", "Se l'email è registrata, riceverai un link di verifica");
  }
}
