package com.example.EcoCompanion.DTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/** Dati di registrazione. codiceInvito e' facoltativo (programma inviti, voce 90). */
public class RegistrationRequestDTO {

  @NotBlank(message = "Username non può essere vuoto")
  @Size(min = 3, max = 50, message = "Username deve avere tra 3 e 50 caratteri")
  private String username;

  @NotBlank(message = "Email non può essere vuota")
  @Email(message = "Formato email non valido")
  @Size(max = 255, message = "Email troppo lunga")
  private String email;

  @NotBlank(message = "Password non può essere vuota")
  @Size(min = 8, max = 100, message = "Password deve avere tra 8 e 100 caratteri")
  private String password;

  @NotBlank(message = "Nome non può essere vuoto")
  @Size(max = 50, message = "Nome troppo lungo")
  private String nome;

  @NotBlank(message = "Cognome non può essere vuoto")
  @Size(max = 50, message = "Cognome troppo lungo")
  private String cognome;

  @NotNull(message = "Data di nascita non può essere vuota")
  @Past(message = "Data di nascita deve essere nel passato")
  private LocalDate dataNascita;

  @NotBlank(message = "Genere non può essere vuoto")
  @Size(max = 30, message = "Genere troppo lungo")
  private String genere;

  @NotBlank(message = "Codice Fiscale non può essere vuoto")
  @Pattern(
      regexp = "^[A-Za-z0-9]{16}$",
      message = "Codice Fiscale non valido (16 caratteri alfanumerici)")
  private String codiceFiscale;

  @Size(max = 32, message = "Codice invito troppo lungo")
  private String codiceInvito;

  public RegistrationRequestDTO() {}

  public RegistrationRequestDTO(
      String username,
      String email,
      String password,
      String nome,
      String cognome,
      LocalDate dataNascita,
      String genere,
      String codiceFiscale) {
    this.username = username;
    this.email = email;
    this.password = password;
    this.nome = nome;
    this.cognome = cognome;
    this.dataNascita = dataNascita;
    this.genere = genere;
    this.codiceFiscale = codiceFiscale;
  }

  public String getUsername() {
    return username;
  }

  public void setUsername(String username) {
    this.username = username;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public String getPassword() {
    return password;
  }

  public void setPassword(String password) {
    this.password = password;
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

  public String getCodiceInvito() {
    return codiceInvito;
  }

  public void setCodiceInvito(String codiceInvito) {
    this.codiceInvito = codiceInvito;
  }
}
