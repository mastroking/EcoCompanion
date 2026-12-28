package com.example.EcoCompanion.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/** Registro di audit (voce 20): login, riscatti, modifiche punti, azioni admin. */
@Entity
@Table(name = "audit_log")
public class AuditLog {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "username", length = 100)
  private String username;

  @Column(name = "azione", nullable = false, length = 50)
  private String azione;

  @Column(name = "dettaglio", length = 1000)
  private String dettaglio;

  @Column(nullable = false)
  private LocalDateTime timestamp = LocalDateTime.now();

  public AuditLog() {}

  public AuditLog(String username, String azione, String dettaglio) {
    this.username = username;
    this.azione = azione;
    this.dettaglio = dettaglio;
  }

  public Long getId() {
    return id;
  }

  public String getUsername() {
    return username;
  }

  public void setUsername(String username) {
    this.username = username;
  }

  public String getAzione() {
    return azione;
  }

  public void setAzione(String azione) {
    this.azione = azione;
  }

  public String getDettaglio() {
    return dettaglio;
  }

  public void setDettaglio(String dettaglio) {
    this.dettaglio = dettaglio;
  }

  public LocalDateTime getTimestamp() {
    return timestamp;
  }

  public void setTimestamp(LocalDateTime timestamp) {
    this.timestamp = timestamp;
  }
}
