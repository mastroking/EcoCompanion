package com.example.EcoCompanion.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.LocalDateTime;

/**
 * Premio riscattabile con i punti. Categoria, immagine e partner per il catalogo (voci 31, 35);
 * validoDa/validoA per le edizioni a tempo limitato (voce 38); disponibilita' e' lo stock (voce
 * 32) decrementato atomicamente al riscatto.
 */
@Entity
@Table(name = "premio")
public class Premio {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String nome;

  private String descrizione;

  @Column(name = "costo_punti", nullable = false)
  private Integer costoPunti;

  @Column(nullable = false)
  private Integer disponibilita = 0;

  @Column(nullable = false)
  private Boolean attivo = true;

  @Column(name = "categoria", length = 100)
  private String categoria;

  @Column(name = "url_immagine", length = 500)
  private String urlImmagine;

  @Column(name = "partner", length = 150)
  private String partner;

  @Column(name = "valido_da")
  private LocalDateTime validoDa;

  @Column(name = "valido_a")
  private LocalDateTime validoA;

  @Version
  @Column(name = "version", nullable = false)
  private Long version = 0L;

  public Premio() {}

  public Premio(String nome, String descrizione, Integer costoPunti, Integer disponibilita) {
    this.nome = nome;
    this.descrizione = descrizione;
    this.costoPunti = costoPunti;
    this.disponibilita = disponibilita;
  }

  public Premio(
      String nome,
      String descrizione,
      Integer costoPunti,
      Integer disponibilita,
      String categoria,
      String urlImmagine,
      String partner) {
    this(nome, descrizione, costoPunti, disponibilita);
    this.categoria = categoria;
    this.urlImmagine = urlImmagine;
    this.partner = partner;
  }

  /** True se attivo, con stock e dentro l'eventuale periodo di validita'. */
  public boolean disponibileOra(LocalDateTime adesso) {
    return Boolean.TRUE.equals(attivo)
        && disponibilita != null
        && disponibilita > 0
        && (validoDa == null || !adesso.isBefore(validoDa))
        && (validoA == null || !adesso.isAfter(validoA));
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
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

  public Integer getCostoPunti() {
    return costoPunti;
  }

  public void setCostoPunti(Integer costoPunti) {
    this.costoPunti = costoPunti;
  }

  public Integer getDisponibilita() {
    return disponibilita;
  }

  public void setDisponibilita(Integer disponibilita) {
    this.disponibilita = disponibilita;
  }

  public Boolean getAttivo() {
    return attivo;
  }

  public void setAttivo(Boolean attivo) {
    this.attivo = attivo;
  }

  public String getCategoria() {
    return categoria;
  }

  public void setCategoria(String categoria) {
    this.categoria = categoria;
  }

  public String getUrlImmagine() {
    return urlImmagine;
  }

  public void setUrlImmagine(String urlImmagine) {
    this.urlImmagine = urlImmagine;
  }

  public String getPartner() {
    return partner;
  }

  public void setPartner(String partner) {
    this.partner = partner;
  }

  public LocalDateTime getValidoDa() {
    return validoDa;
  }

  public void setValidoDa(LocalDateTime validoDa) {
    this.validoDa = validoDa;
  }

  public LocalDateTime getValidoA() {
    return validoA;
  }

  public void setValidoA(LocalDateTime validoA) {
    this.validoA = validoA;
  }

  public Long getVersion() {
    return version;
  }

  public void setVersion(Long version) {
    this.version = version;
  }
}
