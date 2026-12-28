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
 * Token monouso inviato via email: recupero password (voce 13) e verifica email (voce 14). Nel DB
 * sta solo l'hash SHA-256.
 */
@Entity
@Table(name = "token_azione")
public class TokenAzione {

  public static final String TIPO_RESET_PASSWORD = "RESET_PASSWORD";
  public static final String TIPO_VERIFICA_EMAIL = "VERIFICA_EMAIL";

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id", nullable = false)
  private Utente utente;

  @Column(name = "token_hash", nullable = false, unique = true, length = 128)
  private String tokenHash;

  @Column(name = "tipo", nullable = false, length = 30)
  private String tipo;

  @Column(name = "scadenza", nullable = false)
  private LocalDateTime scadenza;

  @Column(name = "usato", nullable = false)
  private boolean usato = false;

  @Column(name = "creato_il", nullable = false)
  private LocalDateTime creatoIl = LocalDateTime.now();

  public TokenAzione() {}

  public TokenAzione(Utente utente, String tokenHash, String tipo, LocalDateTime scadenza) {
    this.utente = utente;
    this.tokenHash = tokenHash;
    this.tipo = tipo;
    this.scadenza = scadenza;
  }

  public boolean valido(String tipoAtteso, LocalDateTime adesso) {
    return !usato
        && tipoAtteso.equals(tipo)
        && scadenza != null
        && adesso.isBefore(scadenza);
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

  public String getTokenHash() {
    return tokenHash;
  }

  public void setTokenHash(String tokenHash) {
    this.tokenHash = tokenHash;
  }

  public String getTipo() {
    return tipo;
  }

  public void setTipo(String tipo) {
    this.tipo = tipo;
  }

  public LocalDateTime getScadenza() {
    return scadenza;
  }

  public void setScadenza(LocalDateTime scadenza) {
    this.scadenza = scadenza;
  }

  public boolean isUsato() {
    return usato;
  }

  public void setUsato(boolean usato) {
    this.usato = usato;
  }

  public LocalDateTime getCreatoIl() {
    return creatoIl;
  }

  public void setCreatoIl(LocalDateTime creatoIl) {
    this.creatoIl = creatoIl;
  }
}
