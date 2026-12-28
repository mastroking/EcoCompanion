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
 * Movimento punti persistito (guadagno, spesa, donazione, quiz, invito, scadenza): e' la fonte
 * dello storico, del tetto giornaliero e della scadenza punti dopo 12 mesi (voce 34). I punti sono
 * con segno: positivi in entrata, negativi in uscita.
 */
@Entity
@Table(name = "movimento_punti")
public class MovimentoPunti {

  public static final String TIPO_GUADAGNO = "GUADAGNO";
  public static final String TIPO_STREAK = "STREAK";
  public static final String TIPO_RISCATTO = "RISCATTO";
  public static final String TIPO_DONAZIONE = "DONAZIONE";
  public static final String TIPO_QUIZ = "QUIZ";
  public static final String TIPO_INVITO = "INVITO";
  public static final String TIPO_SCADENZA = "SCADENZA";
  public static final String TIPO_SFIDA = "SFIDA";

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id", nullable = false)
  private Utente utente;

  @Column(name = "tipo", nullable = false, length = 30)
  private String tipo;

  @Column(name = "punti", nullable = false)
  private int punti;

  @Column(name = "descrizione", length = 500)
  private String descrizione;

  @Column(nullable = false)
  private LocalDateTime timestamp = LocalDateTime.now();

  /** Per i guadagni: data in cui questi punti scadono (null per le spese). */
  @Column(name = "scadenza_punti")
  private LocalDateTime scadenzaPunti;

  @Column(name = "scadenza_processata", nullable = false)
  private boolean scadenzaProcessata = false;

  @Column(name = "avviso_scadenza_inviato", nullable = false)
  private boolean avvisoScadenzaInviato = false;

  public MovimentoPunti() {}

  public MovimentoPunti(Utente utente, String tipo, int punti, String descrizione) {
    this.utente = utente;
    this.tipo = tipo;
    this.punti = punti;
    this.descrizione = descrizione;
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

  public int getPunti() {
    return punti;
  }

  public void setPunti(int punti) {
    this.punti = punti;
  }

  public String getDescrizione() {
    return descrizione;
  }

  public void setDescrizione(String descrizione) {
    this.descrizione = descrizione;
  }

  public LocalDateTime getTimestamp() {
    return timestamp;
  }

  public void setTimestamp(LocalDateTime timestamp) {
    this.timestamp = timestamp;
  }

  public LocalDateTime getScadenzaPunti() {
    return scadenzaPunti;
  }

  public void setScadenzaPunti(LocalDateTime scadenzaPunti) {
    this.scadenzaPunti = scadenzaPunti;
  }

  public boolean isScadenzaProcessata() {
    return scadenzaProcessata;
  }

  public void setScadenzaProcessata(boolean scadenzaProcessata) {
    this.scadenzaProcessata = scadenzaProcessata;
  }

  public boolean isAvvisoScadenzaInviato() {
    return avvisoScadenzaInviato;
  }

  public void setAvvisoScadenzaInviato(boolean avvisoScadenzaInviato) {
    this.avvisoScadenzaInviato = avvisoScadenzaInviato;
  }
}
