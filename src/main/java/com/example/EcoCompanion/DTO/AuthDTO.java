package com.example.EcoCompanion.DTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Richieste e risposte di autenticazione (voci 11-14). */
public final class AuthDTO {

  private AuthDTO() {}

  public record LoginRequest(
      @NotBlank(message = "Username obbligatorio") String username,
      @NotBlank(message = "Password obbligatoria") String password) {}

  /** Coppia di token restituita da login e refresh. expiresIn e' in secondi. */
  public record AuthResponse(
      String accessToken, String refreshToken, String tokenType, long expiresIn, String username) {}

  public record RefreshRequest(
      @NotBlank(message = "Refresh token obbligatorio") String refreshToken) {}

  public record LogoutRequest(String refreshToken) {}

  public record PasswordDimenticataRequest(
      @NotBlank(message = "Email obbligatoria") @Email(message = "Formato email non valido")
          String email) {}

  public record PasswordResetRequest(
      @NotBlank(message = "Token obbligatorio") String token,
      @NotBlank(message = "Nuova password obbligatoria")
          @Size(min = 8, max = 100, message = "La password deve avere tra 8 e 100 caratteri")
          String nuovaPassword) {}

  public record EmailRequest(
      @NotBlank(message = "Email obbligatoria") @Email(message = "Formato email non valido")
          String email) {}
}
