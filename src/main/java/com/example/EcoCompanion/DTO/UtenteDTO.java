package com.example.EcoCompanion.DTO;

import com.example.EcoCompanion.model.Utente;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

/** Profilo utente senza dati sensibili: mai password, mai codice fiscale (voce 51). */
public final class UtenteDTO {

  private UtenteDTO() {}

  public record ProfiloDTO(
      Long id,
      String username,
      String nome,
      String cognome,
      String email,
      boolean emailVerificata,
      String ruolo,
      String urlAvatar,
      int punti,
      int puntiTotaliGuadagnati,
      int livello,
      String livelloNome,
      int streakGiorni,
      String codiceInvito,
      String nomeTeam,
      boolean feedOptIn,
      LocalDateTime dataRegistrazione) {

    public static ProfiloDTO da(Utente utente) {
      return new ProfiloDTO(
          utente.getId(),
          utente.getUsername(),
          utente.getNome(),
          utente.getCognome(),
          utente.getEmail(),
          utente.isEmailVerificata(),
          utente.getRuolo().name(),
          utente.getUrlAvatar(),
          utente.saldoPunti(),
          utente.getPuntiTotaliGuadagnati(),
          utente.getLivello() == null ? 1 : utente.getLivello(),
          utente.livelloNome(),
          utente.getStreakGiorni(),
          utente.getCodiceInvito(),
          utente.getNomeTeam(),
          utente.isFeedOptIn(),
          utente.getDataRegistrazione());
    }
  }

  /** Modifica profilo: tutti i campi facoltativi, si aggiornano solo quelli presenti. */
  public record ProfiloUpdateDTO(
      @Size(max = 500, message = "URL avatar troppo lungo") String urlAvatar,
      Boolean feedOptIn,
      @Size(max = 100, message = "Nome team troppo lungo") String nomeTeam) {}
}
