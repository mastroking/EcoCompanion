package com.example.EcoCompanion.DTO;

import com.example.EcoCompanion.entity.MovimentoPunti;
import com.example.EcoCompanion.model.Utente;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Page;

/** DTO di saldo, storico, classifica, obiettivi e andamento (voci 24-27, 51, 52). */
public final class PuntiDTO {

  private PuntiDTO() {}

  /** Involucro di paginazione stabile per il frontend (voce 52). */
  public record PaginaDTO<T>(
      List<T> content, int page, int size, long totalElements, int totalPages) {

    public static <T> PaginaDTO<T> da(Page<T> pagina) {
      return new PaginaDTO<>(
          pagina.getContent(),
          pagina.getNumber(),
          pagina.getSize(),
          pagina.getTotalElements(),
          pagina.getTotalPages());
    }

    public static <T> PaginaDTO<T> daLista(List<T> tutti, int page, int size) {
      int da = Math.min(page * size, tutti.size());
      int a = Math.min(da + size, tutti.size());
      int totalPages = size == 0 ? 0 : (int) Math.ceil((double) tutti.size() / size);
      return new PaginaDTO<>(tutti.subList(da, a), page, size, tutti.size(), totalPages);
    }
  }

  public record MovimentoDTO(
      Long id, String tipo, int punti, String descrizione, LocalDateTime timestamp) {

    public static MovimentoDTO da(MovimentoPunti movimento) {
      return new MovimentoDTO(
          movimento.getId(),
          movimento.getTipo(),
          movimento.getPunti(),
          movimento.getDescrizione(),
          movimento.getTimestamp());
    }

    @SuppressWarnings("unchecked")
    public static MovimentoDTO daMappa(Map<String, Object> mappa) {
      return new MovimentoDTO(
          null,
          (String) mappa.get("tipo"),
          ((Number) mappa.get("punti")).intValue(),
          (String) mappa.get("descrizione"),
          (LocalDateTime) mappa.get("timestamp"));
    }
  }

  public record ClassificaEntryDTO(
      int posizione,
      String username,
      String urlAvatar,
      int punti,
      int livello,
      String livelloNome,
      String nomeTeam) {

    public static ClassificaEntryDTO da(int posizione, Utente utente) {
      return new ClassificaEntryDTO(
          posizione,
          utente.getUsername(),
          utente.getUrlAvatar(),
          utente.saldoPunti(),
          utente.getLivello() == null ? 1 : utente.getLivello(),
          utente.livelloNome(),
          utente.getNomeTeam());
    }
  }

  public record ObiettivoDTO(
      String periodo, int obiettivo, long puntiGuadagnati, double progressoPercentuale) {}

  public record ObiettiviDTO(ObiettivoDTO settimanale, ObiettivoDTO mensile) {}

  public record PuntoAndamentoDTO(
      LocalDateTime timestamp,
      java.math.BigInteger co2Emissions,
      java.math.BigInteger energyConsumption,
      java.math.BigInteger wasteProduced) {}

  /** Confronto anonimizzato con la media degli altri utenti (voce 27): solo aggregati. */
  public record ConfrontoMediaDTO(
      double tuaMediaCo2,
      double mediaAltriCo2,
      double tuaMediaEnergia,
      double mediaAltriEnergia,
      double tuaMediaRifiuti,
      double mediaAltriRifiuti,
      long numeroUtentiConfrontati) {}
}
