package com.example.EcoCompanion.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/** Evento a tema con moltiplicatore punti (voce 88), es. Settimana della Terra. */
@Entity
@Table(name = "evento")
public class Evento {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "nome", nullable = false, length = 150)
  private String nome;

  @Column(name = "descrizione", length = 500)
  private String descrizione;

  @Column(name = "inizio", nullable = false)
  private LocalDateTime inizio;

  @Column(name = "fine", nullable = false)
  private LocalDateTime fine;

  @Column(name = "moltiplicatore", nullable = false)
  private double moltiplicatore = 1.0;

  @Column(name = "attivo", nullable = false)
  private boolean attivo = true;

  public Evento() {}

  public Evento(
      String nome,
      String descrizione,
      LocalDateTime inizio,
      LocalDateTime fine,
      double moltiplicatore) {
    this.nome = nome;
    this.descrizione = descrizione;
    this.inizio = inizio;
    this.fine = fine;
    this.moltiplicatore = moltiplicatore;
  }

  public boolean inCorso(LocalDateTime adesso) {
    return attivo && !adesso.isBefore(inizio) && !adesso.isAfter(fine);
  }

  public Long getId() {
    return id;
  }

  public String getNome() {
    return nome;
  }

  public void setNome(String nome) {
    this.nome = nome;
  }

  public String getDescrizione() {
    return descrizione;
  }

  public void setDescrizione(String descrizione) {
    this.descrizione = descrizione;
  }

  public LocalDateTime getInizio() {
    return inizio;
  }

  public void setInizio(LocalDateTime inizio) {
    this.inizio = inizio;
  }

  public LocalDateTime getFine() {
    return fine;
  }

  public void setFine(LocalDateTime fine) {
    this.fine = fine;
  }

  public double getMoltiplicatore() {
    return moltiplicatore;
  }

  public void setMoltiplicatore(double moltiplicatore) {
    this.moltiplicatore = moltiplicatore;
  }

  public boolean isAttivo() {
    return attivo;
  }

  public void setAttivo(boolean attivo) {
    this.attivo = attivo;
  }
}
