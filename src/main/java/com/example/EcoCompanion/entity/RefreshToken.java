package com.example.EcoCompanion.entity;

import com.example.EcoCompanion.model.Utente;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/**
 * Refresh token opaco (voce 11): nel DB sta solo l'hash SHA-256, mai il token in chiaro. A ogni
 * uso viene revocato e sostituito (rotazione).
 */
@Entity
@Table(name = "refresh_token")
public class RefreshToken {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id", nullable = false)
  private Utente utente;

  @Column(name = "token_hash", nullable = false, unique = true, length = 128)
  private String tokenHash;

  @Column(name = "scadenza", nullable = false)
  private LocalDateTime scadenza;

  @Column(name = "revocato", nullable = false)
  private boolean revocato = false;

  @Column(name = "creato_il", nullable = false)
  private LocalDateTime creatoIl = LocalDateTime.now();

  public RefreshToken() {}

  public RefreshToken(Utente utente, String tokenHash, LocalDateTime scadenza) {
    this.utente = utente;
    this.tokenHash = tokenHash;
    this.scadenza = scadenza;
  }

  public boolean valido(LocalDateTime adesso) {
    return !revocato && scadenza != null && adesso.isBefore(scadenza);
  }

  public Long getId() {
    return id;
  }

  public Utente getUtente() {
    return utente;
  }

  public void setUtente(Utente utente) {
    this.utente = utente;
  }

  public String getTokenHash() {
    return tokenHash;
  }

  public void setTokenHash(String tokenHash) {
    this.tokenHash = tokenHash;
  }

  public LocalDateTime getScadenza() {
    return scadenza;
  }

  public void setScadenza(LocalDateTime scadenza) {
    this.scadenza = scadenza;
  }

  public boolean isRevocato() {
    return revocato;
  }

  public void setRevocato(boolean revocato) {
    this.revocato = revocato;
  }

  public LocalDateTime getCreatoIl() {
    return creatoIl;
  }

  public void setCreatoIl(LocalDateTime creatoIl) {
    this.creatoIl = creatoIl;
  }
}
