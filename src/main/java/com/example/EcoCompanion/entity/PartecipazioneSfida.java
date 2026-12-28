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
import java.time.LocalDateTime;

/** Partecipazione di un utente a una sfida; i punti contano dall'iscrizione in poi. */
@Entity
@Table(
    name = "partecipazione_sfida",
    uniqueConstraints = @UniqueConstraint(columnNames = {"sfida_id", "user_id"}))
public class PartecipazioneSfida {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "sfida_id", nullable = false)
  private Sfida sfida;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id", nullable = false)
  private Utente utente;

  @Column(name = "iscritto_il", nullable = false)
  private LocalDateTime iscrittoIl = LocalDateTime.now();

  public PartecipazioneSfida() {}

  public PartecipazioneSfida(Sfida sfida, Utente utente) {
    this.sfida = sfida;
    this.utente = utente;
  }

  public Long getId() {
    return id;
  }

  public Sfida getSfida() {
    return sfida;
  }

  public void setSfida(Sfida sfida) {
    this.sfida = sfida;
  }

  public Utente getUtente() {
    return utente;
  }

  public void setUtente(Utente utente) {
    this.utente = utente;
  }

  public LocalDateTime getIscrittoIl() {
    return iscrittoIl;
  }

  public void setIscrittoIl(LocalDateTime iscrittoIl) {
    this.iscrittoIl = iscrittoIl;
  }
}
