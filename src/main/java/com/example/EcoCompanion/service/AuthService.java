package com.example.EcoCompanion.service;

import com.example.EcoCompanion.DTO.AuthDTO.AuthResponse;
import com.example.EcoCompanion.config.EcoProperties;
import com.example.EcoCompanion.entity.RefreshToken;
import com.example.EcoCompanion.entity.TokenAzione;
import com.example.EcoCompanion.entity.TokenRevocato;
import com.example.EcoCompanion.exception.ApiException;
import com.example.EcoCompanion.exception.ErrorCode;
import com.example.EcoCompanion.model.Utente;
import com.example.EcoCompanion.repository.RefreshTokenRepository;
import com.example.EcoCompanion.repository.TokenAzioneRepository;
import com.example.EcoCompanion.repository.TokenRevocatoRepository;
import com.example.EcoCompanion.repository.UtenteRepository;
import com.example.EcoCompanion.security.JwtUtils;
import java.time.LocalDateTime;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Login con blocco account (16), refresh token con rotazione (11), logout con blacklist (12),
 * recupero password (13) e verifica email (14). Ogni evento rilevante va in audit (20).
 */
@Service
public class AuthService {

  private final AuthenticationManager authenticationManager;
  private final UtenteRepository utenteRepository;
  private final RefreshTokenRepository refreshTokenRepository;
  private final TokenRevocatoRepository tokenRevocatoRepository;
  private final TokenAzioneRepository tokenAzioneRepository;
  private final JwtUtils jwtUtils;
  private final PasswordEncoder passwordEncoder;
  private final EmailService emailService;
  private final AuditService auditService;
  private final EcoProperties properties;

  public AuthService(
      AuthenticationManager authenticationManager,
      UtenteRepository utenteRepository,
      RefreshTokenRepository refreshTokenRepository,
      TokenRevocatoRepository tokenRevocatoRepository,
      TokenAzioneRepository tokenAzioneRepository,
      JwtUtils jwtUtils,
      PasswordEncoder passwordEncoder,
      EmailService emailService,
      AuditService auditService,
      EcoProperties properties) {
    this.authenticationManager = authenticationManager;
    this.utenteRepository = utenteRepository;
    this.refreshTokenRepository = refreshTokenRepository;
    this.tokenRevocatoRepository = tokenRevocatoRepository;
    this.tokenAzioneRepository = tokenAzioneRepository;
    this.jwtUtils = jwtUtils;
    this.passwordEncoder = passwordEncoder;
    this.emailService = emailService;
    this.auditService = auditService;
    this.properties = properties;
  }

  public AuthResponse login(String usernameOEmail, String password) {
    Utente utente =
        utenteRepository
            .findByUsername(usernameOEmail)
            .or(() -> utenteRepository.findByEmail(usernameOEmail))
            .orElse(null);
    if (utente != null
        && utente.getBloccatoFinoA() != null
        && utente.getBloccatoFinoA().isAfter(LocalDateTime.now())) {
      auditService.registra(utente.getUsername(), "LOGIN_BLOCCATO", "Tentativo su account bloccato");
      throw new ApiException(
          HttpStatus.LOCKED,
          ErrorCode.ACCOUNT_BLOCCATO,
          "Account temporaneamente bloccato per troppi tentativi falliti");
    }
    String username = utente == null ? usernameOEmail : utente.getUsername();
    try {
      authenticationManager.authenticate(
          new UsernamePasswordAuthenticationToken(username, password));
    } catch (LockedException e) {
      throw new ApiException(
          HttpStatus.LOCKED,
          ErrorCode.ACCOUNT_BLOCCATO,
          "Account temporaneamente bloccato per troppi tentativi falliti");
    } catch (BadCredentialsException e) {
      registraTentativoFallito(utente);
      throw new ApiException(
          HttpStatus.UNAUTHORIZED,
          ErrorCode.CREDENZIALI_NON_VALIDE,
          "Username o password non corretti");
    } catch (AuthenticationException e) {
      throw new ApiException(
          HttpStatus.UNAUTHORIZED,
          ErrorCode.CREDENZIALI_NON_VALIDE,
          "Username o password non corretti");
    }
    // Autenticazione riuscita: azzera tentativi e aggiorna ultimo accesso.
    utente.setTentativiFalliti(0);
    utente.setBloccatoFinoA(null);
    utente.setUltimoAccesso(LocalDateTime.now());
    utenteRepository.save(utente);
    auditService.registra(username, "LOGIN", "Accesso effettuato");
    return emettiToken(utente);
  }

  private void registraTentativoFallito(Utente utente) {
    if (utente == null) {
      auditService.registra(null, "LOGIN_FALLITO", "Username inesistente");
      return;
    }
    int tentativi = utente.getTentativiFalliti() + 1;
    utente.setTentativiFalliti(tentativi);
    if (tentativi >= properties.getSicurezza().getMaxTentativi()) {
      utente.setBloccatoFinoA(
          LocalDateTime.now().plusMinutes(properties.getSicurezza().getBloccoMinuti()));
      utente.setTentativiFalliti(0);
      auditService.registra(
          utente.getUsername(),
          "ACCOUNT_BLOCCATO",
          "Blocco di " + properties.getSicurezza().getBloccoMinuti() + " minuti");
    } else {
      auditService.registra(
          utente.getUsername(), "LOGIN_FALLITO", "Tentativo " + tentativi + " fallito");
    }
    utenteRepository.save(utente);
  }

  /** Rotazione: il refresh usato viene revocato e ne viene emesso uno nuovo. */
  @Transactional
  public AuthResponse refresh(String refreshToken) {
    RefreshToken salvato =
        refreshTokenRepository
            .findByTokenHash(JwtUtils.hashToken(refreshToken))
            .orElseThrow(() -> tokenNonValido());
    if (!salvato.valido(LocalDateTime.now())) {
      throw tokenNonValido();
    }
    salvato.setRevocato(true);
    refreshTokenRepository.save(salvato);
    return emettiToken(salvato.getUtente());
  }

  /** Logout: access token in blacklist e refresh token revocato (se fornito). */
  @Transactional
  public void logout(String username, String accessToken, String refreshToken) {
    if (accessToken != null && jwtUtils.validateToken(accessToken)) {
      String jti = jwtUtils.extractJti(accessToken);
      if (jti != null && !tokenRevocatoRepository.existsByJti(jti)) {
        tokenRevocatoRepository.save(new TokenRevocato(jti, jwtUtils.extractScadenza(accessToken)));
      }
    }
    if (refreshToken != null && !refreshToken.isBlank()) {
      refreshTokenRepository
          .findByTokenHash(JwtUtils.hashToken(refreshToken))
          .ifPresent(
              salvato -> {
                salvato.setRevocato(true);
                refreshTokenRepository.save(salvato);
              });
    }
    auditService.registra(username, "LOGOUT", "Disconnessione");
  }

  private AuthResponse emettiToken(Utente utente) {
    String accessToken = jwtUtils.generateToken(utente.getUsername(), utente.getRuolo().name());
    String refreshToken = jwtUtils.generateRefreshToken();
    refreshTokenRepository.save(
        new RefreshToken(
            utente,
            JwtUtils.hashToken(refreshToken),
            LocalDateTime.now().plusDays(properties.getSicurezza().getRefreshTokenGiorni())));
    return new AuthResponse(
        accessToken, refreshToken, "Bearer", jwtUtils.accessTokenSecondi(), utente.getUsername());
  }

  /** Sempre risposta positiva: non rivela se l'email esiste (voce 13). */
  @Transactional
  public void passwordDimenticata(String email) {
    utenteRepository
        .findByEmail(email)
        .ifPresent(
            utente -> {
              String token = creaTokenAzione(utente, TokenAzione.TIPO_RESET_PASSWORD, 1);
              emailService.inviaResetPassword(utente.getEmail(), token);
              auditService.registra(utente.getUsername(), "RESET_PASSWORD_RICHIESTO", null);
            });
  }

  @Transactional
  public void resetPassword(String token, String nuovaPassword) {
    TokenAzione tokenAzione = trovaTokenAzione(token, TokenAzione.TIPO_RESET_PASSWORD);
    Utente utente = tokenAzione.getUtente();
    utente.setPasswordHash(passwordEncoder.encode(nuovaPassword));
    utente.setTentativiFalliti(0);
    utente.setBloccatoFinoA(null);
    utenteRepository.save(utente);
    tokenAzione.setUsato(true);
    tokenAzioneRepository.save(tokenAzione);
    // Dopo un reset tutte le sessioni esistenti vengono chiuse.
    refreshTokenRepository.revocaTuttiPerUtente(utente.getId());
    auditService.registra(utente.getUsername(), "PASSWORD_REIMPOSTATA", null);
  }

  @Transactional
  public void inviaVerificaEmail(Utente utente) {
    String token = creaTokenAzione(utente, TokenAzione.TIPO_VERIFICA_EMAIL, 24);
    emailService.inviaVerificaEmail(utente.getEmail(), token);
  }

  /** Sempre risposta positiva, come per il recupero password. */
  @Transactional
  public void reinviaVerificaEmail(String email) {
    utenteRepository
        .findByEmail(email)
        .filter(utente -> !utente.isEmailVerificata())
        .ifPresent(this::inviaVerificaEmail);
  }

  @Transactional
  public void verificaEmail(String token) {
    TokenAzione tokenAzione = trovaTokenAzione(token, TokenAzione.TIPO_VERIFICA_EMAIL);
    Utente utente = tokenAzione.getUtente();
    utente.setEmailVerificata(true);
    utenteRepository.save(utente);
    tokenAzione.setUsato(true);
    tokenAzioneRepository.save(tokenAzione);
    auditService.registra(utente.getUsername(), "EMAIL_VERIFICATA", null);
  }

  private String creaTokenAzione(Utente utente, String tipo, int oreValidita) {
    String token = jwtUtils.generateTokenAzione();
    tokenAzioneRepository.save(
        new TokenAzione(
            utente, JwtUtils.hashToken(token), tipo, LocalDateTime.now().plusHours(oreValidita)));
    return token;
  }

  private TokenAzione trovaTokenAzione(String token, String tipo) {
    TokenAzione tokenAzione =
        tokenAzioneRepository
            .findByTokenHash(JwtUtils.hashToken(token))
            .orElseThrow(() -> tokenNonValido());
    if (!tokenAzione.valido(tipo, LocalDateTime.now())) {
      throw tokenNonValido();
    }
    return tokenAzione;
  }

  private ApiException tokenNonValido() {
    return new ApiException(
        HttpStatus.UNAUTHORIZED, ErrorCode.TOKEN_NON_VALIDO, "Token non valido o scaduto");
  }
}
