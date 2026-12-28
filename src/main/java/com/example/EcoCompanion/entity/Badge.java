package com.example.EcoCompanion.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Traguardo sbloccabile (voce 81). Il codice identifica la regola di sblocco. */
@Entity
@Table(name = "badge")
public class Badge {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "codice", nullable = false, unique = true, length = 50)
  private String codice;

  @Column(name = "nome", nullable = false, length = 150)
  private String nome;

  @Column(name = "descrizione", length = 500)
  private String descrizione;

  @Column(name = "icona", length = 100)
  private String icona;

  @Column(name = "soglia", nullable = false)
  private int soglia = 0;

  public Badge() {}

  public Badge(String codice, String nome, String descrizione, String icona, int soglia) {
    this.codice = codice;
    this.nome = nome;
    this.descrizione = descrizione;
    this.icona = icona;
    this.soglia = soglia;
  }

  public Long getId() {
    return id;
  }

  public String getCodice() {
    return codice;
  }

  public void setCodice(String codice) {
    this.codice = codice;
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

  public String getIcona() {
    return icona;
  }

  public void setIcona(String icona) {
    this.icona = icona;
  }

  public int getSoglia() {
    return soglia;
  }

  public void setSoglia(int soglia) {
    this.soglia = soglia;
  }
}
