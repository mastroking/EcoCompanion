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

/** Evento del feed attivita' (voce 84), creato solo per utenti che hanno dato il consenso. */
@Entity
@Table(name = "feed_evento")
public class FeedEvento {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id", nullable = false)
  private Utente utente;

  @Column(name = "tipo", nullable = false, length = 30)
  private String tipo;

  @Column(name = "messaggio", nullable = false, length = 500)
  private String messaggio;

  @Column(nullable = false)
  private LocalDateTime timestamp = LocalDateTime.now();

  public FeedEvento() {}

  public FeedEvento(Utente utente, String tipo, String messaggio) {
    this.utente = utente;
    this.tipo = tipo;
    this.messaggio = messaggio;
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

  public String getTipo() {
    return tipo;
  }

  public void setTipo(String tipo) {
    this.tipo = tipo;
  }

  public String getMessaggio() {
    return messaggio;
  }

  public void setMessaggio(String messaggio) {
    this.messaggio = messaggio;
  }

  public LocalDateTime getTimestamp() {
    return timestamp;
  }

  public void setTimestamp(LocalDateTime timestamp) {
    this.timestamp = timestamp;
  }
}
