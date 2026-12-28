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
 * Riscatto di un premio. Stati (voce 36): IN_ATTESA, CONSEGNATO, SCADUTO, ANNULLATO. Il codice
 * univoco (voce 33) e' quello mostrato anche come QR; scadenzaRitiro e' il termine per ritirarlo.
 */
@Entity
@Table(name = "riscatto")
public class Riscatto {

  public static final String STATO_IN_ATTESA = "IN_ATTESA";
  public static final String STATO_CONSEGNATO = "CONSEGNATO";
  public static final String STATO_SCADUTO = "SCADUTO";
  public static final String STATO_ANNULLATO = "ANNULLATO";

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id", nullable = false)
  private Utente utente;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "premio_id", nullable = false)
  private Premio premio;

  @Column(name = "punti_spesi", nullable = false)
  private Integer puntiSpesi;

  @Column(nullable = false)
  private LocalDateTime timestamp = LocalDateTime.now();

  @Column(nullable = false)
  private String stato = STATO_IN_ATTESA;

  @Column(name = "codice", unique = true, length = 32)
  private String codice;

  @Column(name = "scadenza_ritiro")
  private LocalDateTime scadenzaRitiro;

  public Riscatto() {}

  public Riscatto(Utente utente, Premio premio, Integer puntiSpesi) {
    this.utente = utente;
    this.premio = premio;
    this.puntiSpesi = puntiSpesi;
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public Utente getUtente() {
    return utente;
  }

  public void setUtente(Utente utente) {
    this.utente = utente;
  }

  public Premio getPremio() {
    return premio;
  }

  public void setPremio(Premio premio) {
    this.premio = premio;
  }

  public Integer getPuntiSpesi() {
    return puntiSpesi;
  }

  public void setPuntiSpesi(Integer puntiSpesi) {
    this.puntiSpesi = puntiSpesi;
  }

  public LocalDateTime getTimestamp() {
    return timestamp;
  }

  public void setTimestamp(LocalDateTime timestamp) {
    this.timestamp = timestamp;
  }

  public String getStato() {
    return stato;
  }

  public void setStato(String stato) {
    this.stato = stato;
  }

  public String getCodice() {
    return codice;
  }

  public void setCodice(String codice) {
    this.codice = codice;
  }

  public LocalDateTime getScadenzaRitiro() {
    return scadenzaRitiro;
  }

  public void setScadenzaRitiro(LocalDateTime scadenzaRitiro) {
    this.scadenzaRitiro = scadenzaRitiro;
  }
}
