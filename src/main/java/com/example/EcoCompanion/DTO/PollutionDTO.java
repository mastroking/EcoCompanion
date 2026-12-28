package com.example.EcoCompanion.DTO;

import com.example.EcoCompanion.entity.PollutionData;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigInteger;
import java.time.LocalDateTime;

/** DTO dei rilevamenti di inquinamento (voce 51: mai entita' nelle risposte). */
public final class PollutionDTO {

  private PollutionDTO() {}

  public record PollutionRequestDTO(
      @NotNull(message = "Emissioni CO2 obbligatorie")
          @PositiveOrZero(message = "Le emissioni CO2 non possono essere negative")
          BigInteger co2Emissions,
      @NotNull(message = "Consumo energetico obbligatorio")
          @PositiveOrZero(message = "Il consumo energetico non può essere negativo")
          BigInteger energyConsumption,
      @NotNull(message = "Rifiuti prodotti obbligatori")
          @PositiveOrZero(message = "I rifiuti prodotti non possono essere negativi")
          BigInteger wasteProduced) {}

  public record PollutionDataDTO(
      Long id,
      LocalDateTime timestamp,
      BigInteger co2Emissions,
      BigInteger energyConsumption,
      BigInteger wasteProduced) {

    public static PollutionDataDTO da(PollutionData dato) {
      return new PollutionDataDTO(
          dato.getId(),
          dato.getTimestamp(),
          dato.getCo2Emissions(),
          dato.getEnergyConsumption(),
          dato.getWasteProduced());
    }
  }

  /** Esito di un rilevamento: dato salvato piu' punti e streak aggiornati. */
  public record EsitoRilevamentoDTO(
      PollutionDataDTO rilevamento,
      int puntiGuadagnati,
      int saldoPunti,
      int streakGiorni,
      String livelloNome) {}

  public record PollutionStatsDTO(
      long numeroRilevamenti,
      BigInteger totaleCo2,
      BigInteger totaleEnergia,
      BigInteger totaleRifiuti,
      double mediaCo2,
      double mediaEnergia,
      double mediaRifiuti) {}

  public record ImportCsvDTO(int righeImportate, int righeScartate, int puntiGuadagnati) {}
}
