package com.example.EcoCompanion.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Causa ambientale a cui donare i punti (voce 39). */
@Entity
@Table(name = "causa_donazione")
public class CausaDonazione {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "nome", nullable = false, length = 150)
  private String nome;

  @Column(name = "descrizione", length = 500)
  private String descrizione;

  @Column(name = "attiva", nullable = false)
  private boolean attiva = true;

  @Column(name = "punti_donati_totali", nullable = false)
  private long puntiDonatiTotali = 0;

  public CausaDonazione() {}

  public CausaDonazione(String nome, String descrizione) {
    this.nome = nome;
    this.descrizione = descrizione;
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

  public boolean isAttiva() {
    return attiva;
  }

  public void setAttiva(boolean attiva) {
    this.attiva = attiva;
  }

  public long getPuntiDonatiTotali() {
    return puntiDonatiTotali;
  }

  public void setPuntiDonatiTotali(long puntiDonatiTotali) {
    this.puntiDonatiTotali = puntiDonatiTotali;
  }
}
