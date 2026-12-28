package com.example.EcoCompanion.DTO;

import com.example.EcoCompanion.entity.CausaDonazione;
import com.example.EcoCompanion.entity.Premio;
import com.example.EcoCompanion.entity.Riscatto;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.List;

/** DTO di premi, riscatti, carrello e donazioni (voci 31-40, 51). */
public final class PremioDTO {

  private PremioDTO() {}

  public record PremioCatalogoDTO(
      Long id,
      String nome,
      String descrizione,
      Integer costoPunti,
      Integer disponibilita,
      Boolean attivo,
      String categoria,
      String urlImmagine,
      String partner,
      LocalDateTime validoDa,
      LocalDateTime validoA,
      boolean disponibile) {

    public static PremioCatalogoDTO da(Premio premio) {
      return new PremioCatalogoDTO(
          premio.getId(),
          premio.getNome(),
          premio.getDescrizione(),
          premio.getCostoPunti(),
          premio.getDisponibilita(),
          premio.getAttivo(),
          premio.getCategoria(),
          premio.getUrlImmagine(),
          premio.getPartner(),
          premio.getValidoDa(),
          premio.getValidoA(),
          premio.disponibileOra(LocalDateTime.now()));
    }
  }

  /** Creazione/modifica premio dall'area admin (voce 17). */
  public record PremioRequestDTO(
      @NotBlank(message = "Nome premio obbligatorio") @Size(max = 150, message = "Nome troppo lungo")
          String nome,
      @Size(max = 500, message = "Descrizione troppo lunga") String descrizione,
      @NotNull(message = "Costo in punti obbligatorio")
          @Min(value = 1, message = "Il costo deve essere almeno 1 punto")
          Integer costoPunti,
      @NotNull(message = "Disponibilità obbligatoria")
          @Min(value = 0, message = "La disponibilità non può essere negativa")
          Integer disponibilita,
      Boolean attivo,
      @Size(max = 100, message = "Categoria troppo lunga") String categoria,
      @Size(max = 500, message = "URL immagine troppo lungo") String urlImmagine,
      @Size(max = 150, message = "Partner troppo lungo") String partner,
      LocalDateTime validoDa,
      LocalDateTime validoA) {}

  public record RiscattoDTO(
      Long riscattoId,
      Long premioId,
      String premio,
      String categoria,
      String partner,
      Integer puntiSpesi,
      String stato,
      String codice,
      LocalDateTime timestamp,
      LocalDateTime scadenzaRitiro,
      String qrUrl) {

    public static RiscattoDTO da(Riscatto riscatto) {
      Premio premio = riscatto.getPremio();
      return new RiscattoDTO(
          riscatto.getId(),
          premio == null ? null : premio.getId(),
          premio == null ? null : premio.getNome(),
          premio == null ? null : premio.getCategoria(),
          premio == null ? null : premio.getPartner(),
          riscatto.getPuntiSpesi(),
          riscatto.getStato(),
          riscatto.getCodice(),
          riscatto.getTimestamp(),
          riscatto.getScadenzaRitiro(),
          "/api/premi/riscatti/" + riscatto.getId() + "/qr.svg");
    }
  }

  public record CarrelloRequestDTO(
      @NotEmpty(message = "Il carrello è vuoto") List<Long> premioIds) {}

  public record DonazioneRequestDTO(
      @NotNull(message = "Causa obbligatoria") Long causaId,
      @NotNull(message = "Punti da donare obbligatori")
          @Min(value = 1, message = "Devi donare almeno 1 punto")
          Integer punti) {}

  public record CausaDTO(Long id, String nome, String descrizione, long puntiDonatiTotali) {
    public static CausaDTO da(CausaDonazione causa) {
      return new CausaDTO(
          causa.getId(), causa.getNome(), causa.getDescrizione(), causa.getPuntiDonatiTotali());
    }
  }

  public record StatoRiscattoRequestDTO(
      @NotBlank(message = "Stato obbligatorio") String stato) {}
}
