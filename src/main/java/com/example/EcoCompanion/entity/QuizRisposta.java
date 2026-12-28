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
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Risposta al quiz giornaliero (voce 87): una sola al giorno per utente. */
@Entity
@Table(
    name = "quiz_risposta",
    uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "data"}))
public class QuizRisposta {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id", nullable = false)
  private Utente utente;

  @Column(name = "domanda_id", nullable = false)
  private Long domandaId;

  @Column(name = "corretta", nullable = false)
  private boolean corretta;

  @Column(name = "data", nullable = false)
  private LocalDate data;

  @Column(nullable = false)
  private LocalDateTime timestamp = LocalDateTime.now();

  public QuizRisposta() {}

  public QuizRisposta(Utente utente, Long domandaId, boolean corretta, LocalDate data) {
    this.utente = utente;
    this.domandaId = domandaId;
    this.corretta = corretta;
    this.data = data;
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

  public Long getDomandaId() {
    return domandaId;
  }

  public void setDomandaId(Long domandaId) {
    this.domandaId = domandaId;
  }

  public boolean isCorretta() {
    return corretta;
  }

  public void setCorretta(boolean corretta) {
    this.corretta = corretta;
  }

  public LocalDate getData() {
    return data;
  }

  public void setData(LocalDate data) {
    this.data = data;
  }

  public LocalDateTime getTimestamp() {
    return timestamp;
  }

  public void setTimestamp(LocalDateTime timestamp) {
    this.timestamp = timestamp;
  }
}
