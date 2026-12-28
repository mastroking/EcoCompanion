package com.example.EcoCompanion.DTO;

import jakarta.validation.constraints.PositiveOrZero;
import java.util.Map;

/** DTO di meteo/qualita' aria (voce 29) e calcolatore impronta (voce 30). */
public final class ContestoDTO {

  private ContestoDTO() {}

  /**
   * Contesto locale da Open-Meteo. Se il servizio esterno non risponde, disponibile=false e gli
   * altri campi sono null: il frontend mostra un messaggio invece di rompersi.
   */
  public record MeteoAriaDTO(
      boolean disponibile,
      double latitudine,
      double longitudine,
      Double temperaturaC,
      Integer umiditaPercentuale,
      Double ventoKmh,
      Integer codiceMeteo,
      Double indiceQualitaAria,
      Double pm25,
      Double pm10,
      String fonte) {}

  public record ImprontaRequestDTO(
      @PositiveOrZero(message = "I km in auto non possono essere negativi") Double kmAuto,
      @PositiveOrZero(message = "I km in volo non possono essere negativi") Double kmVolo,
      @PositiveOrZero(message = "I kWh non possono essere negativi") Double kwh,
      @PositiveOrZero(message = "I kg di rifiuti non possono essere negativi") Double kgRifiuti) {}

  public record ImprontaDTO(
      double kgCo2Totali,
      Map<String, Double> dettaglioKgCo2,
      Map<String, Double> fattoriUsati,
      String suggerimento) {}
}
