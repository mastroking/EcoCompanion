package com.example.EcoCompanion.security;

import com.example.EcoCompanion.config.EcoProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Base64;
import java.util.Date;
import java.util.HexFormat;
import java.util.UUID;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Access token JWT brevi (15 minuti di default, configurabili) con jti e claim ruolo, piu' refresh
 * token opachi (voci 11, 12). Il costruttore con sola chiave resta per i test esistenti.
 */
@Component
public class JwtUtils {

  private static final SecureRandom RANDOM = new SecureRandom();

  private final SecretKey key;
  private final long accessTokenMillis;

  public JwtUtils(String secret) {
    this(secret, 15);
  }

  @Autowired
  public JwtUtils(@Value("${jwt.secret:}") String secret, EcoProperties properties) {
    this(secret, properties.getSicurezza().getAccessTokenMinuti());
  }

  private JwtUtils(String secret, int accessTokenMinuti) {
    if (secret == null || secret.isBlank()) {
      throw new IllegalStateException(
          "jwt.secret non configurato: imposta la variabile d'ambiente JWT_SECRET "
              + "con una chiave Base64 di almeno 256 bit");
    }
    this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret.trim()));
    this.accessTokenMillis = Math.max(1, accessTokenMinuti) * 60_000L;
  }

  public String generateToken(String username) {
    return generateToken(username, "USER");
  }

  public String generateToken(String username, String ruolo) {
    Date adesso = new Date();
    return Jwts.builder()
        .subject(username)
        .id(UUID.randomUUID().toString())
        .claim("ruolo", ruolo == null ? "USER" : ruolo)
        .issuedAt(adesso)
        .expiration(new Date(adesso.getTime() + accessTokenMillis))
        .signWith(key)
        .compact();
  }

  public long accessTokenSecondi() {
    return accessTokenMillis / 1000;
  }

  public String extractUsername(String token) {
    return claims(token).getSubject();
  }

  public String extractRuolo(String token) {
    Object ruolo = claims(token).get("ruolo");
    return ruolo == null ? "USER" : ruolo.toString();
  }

  public String extractJti(String token) {
    return claims(token).getId();
  }

  public LocalDateTime extractScadenza(String token) {
    Date scadenza = claims(token).getExpiration();
    return scadenza == null
        ? LocalDateTime.now().plusMinutes(15)
        : LocalDateTime.ofInstant(scadenza.toInstant(), ZoneId.systemDefault());
  }

  public boolean validateToken(String token) {
    try {
      claims(token);
      return true;
    } catch (JwtException | IllegalArgumentException e) {
      return false;
    }
  }

  private Claims claims(String token) {
    return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
  }

  /** Refresh token opaco casuale: nel DB si salva solo {@link #hashToken(String)}. */
  public String generateRefreshToken() {
    byte[] bytes = new byte[48];
    RANDOM.nextBytes(bytes);
    return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
  }

  /** Token monouso per email (reset password, verifica email). */
  public String generateTokenAzione() {
    return generateRefreshToken();
  }

  public static String hashToken(String token) {
    try {
      MessageDigest digest = MessageDigest.getInstance("SHA-256");
      return HexFormat.of().formatHex(digest.digest(token.getBytes(StandardCharsets.UTF_8)));
    } catch (NoSuchAlgorithmException e) {
      throw new IllegalStateException("SHA-256 non disponibile", e);
    }
  }
}
