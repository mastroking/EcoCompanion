package com.example.EcoCompanion.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Utente registrato. Oltre ai dati anagrafici contiene saldo punti, livello, ruolo, stato di
 * sicurezza (tentativi falliti, blocco, verifica email), streak, codice invito e team.
 */
@Entity
@Table(name = "Utente")
public class Utente {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String nome;

  @Column(nullable = false)
  private String cognome;

  @Column(name = "data_nascita", nullable = false)
  private LocalDate dataNascita;

  @Column(name = "genere")
  private String genere;

  @Column(name = "codice_fiscale", nullable = false, unique = true, length = 16)
  private String codiceFiscale;

  @Column(nullable = false, unique = true)
  private String email;

  @Column(nullable = false, unique = true)
  private String username;

  @Column(name = "password_hash", nullable = false)
  private String passwordHash;

  @Column(name = "data_registrazione", nullable = false)
  private LocalDateTime dataRegistrazione;

  @Column(name = "ultimo_accesso")
  private LocalDateTime ultimoAccesso;

  @Column(name = "punti_ecologici", nullable = false)
  private Integer puntiEcologici;

  @Column(nullable = false)
  private Integer livello;

  @Column(name = "url_avatar")
  private String urlAvatar;

  @Enumerated(EnumType.STRING)
  @Column(name = "ruolo", nullable = false, length = 20)
  private Ruolo ruolo = Ruolo.USER;

  @Column(name = "email_verificata", nullable = false)
  private boolean emailVerificata = false;

  @Column(name = "tentativi_falliti", nullable = false)
  private int tentativiFalliti = 0;

  @Column(name = "bloccato_fino_a")
  private LocalDateTime bloccatoFinoA;

  /** Punti guadagnati in tutta la vita dell'account: base per livelli Bronzo/Argento/Oro. */
  @Column(name = "punti_totali_guadagnati", nullable = false)
  private int puntiTotaliGuadagnati = 0;

  @Column(name = "streak_giorni", nullable = false)
  private int streakGiorni = 0;

  @Column(name = "ultimo_rilevamento")
  private LocalDate ultimoRilevamento;

  @Column(name = "codice_invito", unique = true, length = 32)
  private String codiceInvito;

  /** Username di chi ha invitato questo utente, se si e' registrato con un codice invito. */
  @Column(name = "invitato_da", length = 100)
  private String invitatoDa;

  @Column(name = "team_id")
  private Long teamId;

  @Column(name = "nome_team", length = 100)
  private String nomeTeam;

  /** Consenso alla pubblicazione delle proprie attivita' nel feed (voce 84). */
  @Column(name = "feed_opt_in", nullable = false)
  private boolean feedOptIn = false;

  /** Lock ottimistico su saldo punti e modifiche concorrenti (voce 58). */
  @Version
  @Column(name = "version", nullable = false)
  private Long version = 0L;

  public Utente() {
    this.dataRegistrazione = LocalDateTime.now();
    this.puntiEcologici = 0;
    this.livello = 1;
  }

  public Utente(
      String nome,
      String cognome,
      LocalDate dataNascita,
      String genere,
      String codiceFiscale,
      String email,
      String username,
      String passwordHash) {
    this.nome = nome;
    this.cognome = cognome;
    this.dataNascita = dataNascita;
    this.genere = genere;
    this.codiceFiscale = codiceFiscale;
    this.email = email;
    this.username = username;
    this.passwordHash = passwordHash;
    this.dataRegistrazione = LocalDateTime.now();
    this.puntiEcologici = 0;
    this.livello = 1;
  }

  /** Nome del livello dai punti totali guadagnati (voce 24). */
  public String livelloNome() {
    if (puntiTotaliGuadagnati >= 1500) {
      return "Oro";
    }
    if (puntiTotaliGuadagnati >= 500) {
      return "Argento";
    }
    return "Bronzo";
  }

  public int saldoPunti() {
    return puntiEcologici == null ? 0 : puntiEcologici;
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

  public String getCognome() {
    return cognome;
  }

  public void setCognome(String cognome) {
    this.cognome = cognome;
  }

  public LocalDate getDataNascita() {
    return dataNascita;
  }

  public void setDataNascita(LocalDate dataNascita) {
    this.dataNascita = dataNascita;
  }

  public String getGenere() {
    return genere;
  }

  public void setGenere(String genere) {
    this.genere = genere;
  }

  public String getCodiceFiscale() {
    return codiceFiscale;
  }

  public void setCodiceFiscale(String codiceFiscale) {
    this.codiceFiscale = codiceFiscale;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public String getUsername() {
    return username;
  }

  public void setUsername(String username) {
    this.username = username;
  }

  public String getPasswordHash() {
    return passwordHash;
  }

  public void setPasswordHash(String passwordHash) {
    this.passwordHash = passwordHash;
  }

  public LocalDateTime getDataRegistrazione() {
    return dataRegistrazione;
  }

  public void setDataRegistrazione(LocalDateTime dataRegistrazione) {
    this.dataRegistrazione = dataRegistrazione;
  }

  public LocalDateTime getUltimoAccesso() {
    return ultimoAccesso;
  }

  public void setUltimoAccesso(LocalDateTime ultimoAccesso) {
    this.ultimoAccesso = ultimoAccesso;
  }

  public Integer getPuntiEcologici() {
    return puntiEcologici;
  }

  public void setPuntiEcologici(Integer puntiEcologici) {
    this.puntiEcologici = puntiEcologici;
  }

  public Integer getLivello() {
    return livello;
  }

  public void setLivello(Integer livello) {
    this.livello = livello;
  }

  public String getUrlAvatar() {
    return urlAvatar;
  }

  public void setUrlAvatar(String urlAvatar) {
    this.urlAvatar = urlAvatar;
  }

  public Ruolo getRuolo() {
    return ruolo == null ? Ruolo.USER : ruolo;
  }

  public void setRuolo(Ruolo ruolo) {
    this.ruolo = ruolo;
  }

  public boolean isEmailVerificata() {
    return emailVerificata;
  }

  public void setEmailVerificata(boolean emailVerificata) {
    this.emailVerificata = emailVerificata;
  }

  public int getTentativiFalliti() {
    return tentativiFalliti;
  }

  public void setTentativiFalliti(int tentativiFalliti) {
    this.tentativiFalliti = tentativiFalliti;
  }

  public LocalDateTime getBloccatoFinoA() {
    return bloccatoFinoA;
  }

  public void setBloccatoFinoA(LocalDateTime bloccatoFinoA) {
    this.bloccatoFinoA = bloccatoFinoA;
  }

  public int getPuntiTotaliGuadagnati() {
    return puntiTotaliGuadagnati;
  }

  public void setPuntiTotaliGuadagnati(int puntiTotaliGuadagnati) {
    this.puntiTotaliGuadagnati = puntiTotaliGuadagnati;
  }

  public int getStreakGiorni() {
    return streakGiorni;
  }

  public void setStreakGiorni(int streakGiorni) {
    this.streakGiorni = streakGiorni;
  }

  public LocalDate getUltimoRilevamento() {
    return ultimoRilevamento;
  }

  public void setUltimoRilevamento(LocalDate ultimoRilevamento) {
    this.ultimoRilevamento = ultimoRilevamento;
  }

  public String getCodiceInvito() {
    return codiceInvito;
  }

  public void setCodiceInvito(String codiceInvito) {
    this.codiceInvito = codiceInvito;
  }

  public String getInvitatoDa() {
    return invitatoDa;
  }

  public void setInvitatoDa(String invitatoDa) {
    this.invitatoDa = invitatoDa;
  }

  public Long getTeamId() {
    return teamId;
  }

  public void setTeamId(Long teamId) {
    this.teamId = teamId;
  }

  public String getNomeTeam() {
    return nomeTeam;
  }

  public void setNomeTeam(String nomeTeam) {
    this.nomeTeam = nomeTeam;
  }

  public boolean isFeedOptIn() {
    return feedOptIn;
  }

  public void setFeedOptIn(boolean feedOptIn) {
    this.feedOptIn = feedOptIn;
  }

  public Long getVersion() {
    return version;
  }

  public void setVersion(Long version) {
    this.version = version;
  }

  @Override
  public String toString() {
    // Mai passwordHash, codice fiscale o altri dati sensibili nei log.
    return "Utente{id="
        + id
        + ", username='"
        + username
        + '\''
        + ", puntiEcologici="
        + puntiEcologici
        + ", livello="
        + livello
        + ", ruolo="
        + ruolo
        + '}';
  }
}
