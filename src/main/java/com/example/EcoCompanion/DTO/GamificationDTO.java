package com.example.EcoCompanion.DTO;

import com.example.EcoCompanion.entity.Badge;
import com.example.EcoCompanion.entity.Evento;
import com.example.EcoCompanion.entity.FeedEvento;
import com.example.EcoCompanion.entity.Sfida;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** DTO di badge, sfide, team, feed, quiz, eventi, mappa e condivisione (voci 81-90). */
public final class GamificationDTO {

  private GamificationDTO() {}

  public record BadgeDTO(
      Long id,
      String codice,
      String nome,
      String descrizione,
      String icona,
      int soglia,
      boolean ottenuto,
      LocalDateTime ottenutoIl) {

    public static BadgeDTO da(Badge badge, LocalDateTime ottenutoIl) {
      return new BadgeDTO(
          badge.getId(),
          badge.getCodice(),
          badge.getNome(),
          badge.getDescrizione(),
          badge.getIcona(),
          badge.getSoglia(),
          ottenutoIl != null,
          ottenutoIl);
    }
  }

  public record SfidaRequestDTO(
      @NotBlank(message = "Nome sfida obbligatorio") @Size(max = 150, message = "Nome troppo lungo")
          String nome,
      @Size(max = 500, message = "Descrizione troppo lunga") String descrizione,
      @NotNull(message = "Obiettivo in punti obbligatorio")
          @Min(value = 1, message = "L'obiettivo deve essere almeno 1 punto")
          Integer obiettivoPunti,
      LocalDate scadenza) {}

  public record SfidaDTO(
      Long id,
      String nome,
      String descrizione,
      int obiettivoPunti,
      String creataDa,
      LocalDate scadenza,
      long partecipanti,
      boolean partecipi) {

    public static SfidaDTO da(Sfida sfida, long partecipanti, boolean partecipi) {
      return new SfidaDTO(
          sfida.getId(),
          sfida.getNome(),
          sfida.getDescrizione(),
          sfida.getObiettivoPunti(),
          sfida.getCreataDa(),
          sfida.getScadenza(),
          partecipanti,
          partecipi);
    }
  }

  public record ClassificaSfidaEntryDTO(
      int posizione, String username, long puntiGuadagnati, boolean obiettivoRaggiunto) {}

  public record TeamDTO(
      Long teamId, String nomeTeam, long membri, long puntiTotali, double puntiMedi) {}

  public record TeamRequestDTO(
      @NotBlank(message = "Nome team obbligatorio")
          @Size(max = 100, message = "Nome team troppo lungo")
          String nomeTeam) {}

  public record FeedEventoDTO(
      Long id, String username, String urlAvatar, String tipo, String messaggio,
      LocalDateTime timestamp) {

    public static FeedEventoDTO da(FeedEvento evento) {
      return new FeedEventoDTO(
          evento.getId(),
          evento.getUtente().getUsername(),
          evento.getUtente().getUrlAvatar(),
          evento.getTipo(),
          evento.getMessaggio(),
          evento.getTimestamp());
    }
  }

  public record QuizDomandaDTO(
      Long id, String domanda, List<String> opzioni, boolean giaRisposto) {}

  public record QuizRispostaRequestDTO(
      @NotNull(message = "Domanda obbligatoria") Long domandaId,
      @NotNull(message = "Risposta obbligatoria")
          @Min(value = 0, message = "Indice risposta non valido")
          Integer indiceRisposta) {}

  public record QuizEsitoDTO(
      boolean corretta, int puntiGuadagnati, int indiceCorretto, String spiegazione) {}

  public record EventoDTO(
      Long id,
      String nome,
      String descrizione,
      LocalDateTime inizio,
      LocalDateTime fine,
      double moltiplicatore,
      boolean inCorso) {

    public static EventoDTO da(Evento evento) {
      return new EventoDTO(
          evento.getId(),
          evento.getNome(),
          evento.getDescrizione(),
          evento.getInizio(),
          evento.getFine(),
          evento.getMoltiplicatore(),
          evento.inCorso(LocalDateTime.now()));
    }
  }

  public record EventoRequestDTO(
      @NotBlank(message = "Nome evento obbligatorio") String nome,
      @Size(max = 500, message = "Descrizione troppo lunga") String descrizione,
      @NotNull(message = "Inizio obbligatorio") LocalDateTime inizio,
      @NotNull(message = "Fine obbligatoria") LocalDateTime fine,
      @NotNull(message = "Moltiplicatore obbligatorio") Double moltiplicatore) {}

  /** Punto verde sulla mappa (voce 89): dati seed, pronti per una fonte reale. */
  public record AzioneVerdeDTO(
      Long id, String nome, String tipo, String descrizione, double latitudine, double longitudine) {}

  public record CondivisioneDTO(
      String testo, String link, String whatsappUrl, String telegramUrl, String xUrl) {}

  public record InvitoDTO(String codiceInvito, String linkRegistrazione, int puntiPerInvito,
      long amiciInvitati) {}
}
