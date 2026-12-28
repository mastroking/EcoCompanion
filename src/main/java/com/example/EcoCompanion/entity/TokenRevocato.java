package com.example.EcoCompanion.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/** Blacklist degli access token revocati al logout (voce 12), identificati dal claim jti. */
@Entity
@Table(name = "token_revocato")
public class TokenRevocato {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "jti", nullable = false, unique = true, length = 100)
  private String jti;

  /** Scadenza naturale del token: dopo questa data la riga puo' essere ripulita. */
  @Column(name = "scadenza", nullable = false)
  private LocalDateTime scadenza;

  public TokenRevocato() {}

  public TokenRevocato(String jti, LocalDateTime scadenza) {
    this.jti = jti;
    this.scadenza = scadenza;
  }

  public Long getId() {
    return id;
  }

  public String getJti() {
    return jti;
  }

  public void setJti(String jti) {
    this.jti = jti;
  }

  public LocalDateTime getScadenza() {
    return scadenza;
  }

  public void setScadenza(LocalDateTime scadenza) {
    this.scadenza = scadenza;
  }
}
