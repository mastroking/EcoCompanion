package com.example.EcoCompanion.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Sfida tra utenti (voce 82): obiettivo di punti da guadagnare entro la scadenza. */
@Entity
@Table(name = "sfida")
public class Sfida {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "nome", nullable = false, length = 150)
  private String nome;

  @Column(name = "descrizione", length = 500)
  private String descrizione;

  @Column(name = "obiettivo_punti", nullable = false)
  private int obiettivoPunti;

  @Column(name = "creata_da", length = 100)
  private String creataDa;

  @Column(name = "scadenza")
  private LocalDate scadenza;

  @Column(name = "creata_il", nullable = false)
  private LocalDateTime creataIl = LocalDateTime.now();

  public Sfida() {}

  public Sfida(
      String nome, String descrizione, int obiettivoPunti, String creataDa, LocalDate scadenza) {
    this.nome = nome;
    this.descrizione = descrizione;
    this.obiettivoPunti = obiettivoPunti;
    this.creataDa = creataDa;
    this.scadenza = scadenza;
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

  public int getObiettivoPunti() {
    return obiettivoPunti;
  }

  public void setObiettivoPunti(int obiettivoPunti) {
    this.obiettivoPunti = obiettivoPunti;
  }

  public String getCreataDa() {
    return creataDa;
  }

  public void setCreataDa(String creataDa) {
    this.creataDa = creataDa;
  }

  public LocalDate getScadenza() {
    return scadenza;
  }

  public void setScadenza(LocalDate scadenza) {
    this.scadenza = scadenza;
  }

  public LocalDateTime getCreataIl() {
    return creataIl;
  }

  public void setCreataIl(LocalDateTime creataIl) {
    this.creataIl = creataIl;
  }
}
