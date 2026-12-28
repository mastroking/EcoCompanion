package com.example.EcoCompanion.service;

import com.example.EcoCompanion.DTO.PollutionDTO.EsitoRilevamentoDTO;
import com.example.EcoCompanion.DTO.PollutionDTO.ImportCsvDTO;
import com.example.EcoCompanion.DTO.PollutionDTO.PollutionDataDTO;
import com.example.EcoCompanion.DTO.PollutionDTO.PollutionStatsDTO;
import com.example.EcoCompanion.config.EcoProperties;
import com.example.EcoCompanion.entity.Evento;
import com.example.EcoCompanion.entity.MovimentoPunti;
import com.example.EcoCompanion.entity.PollutionData;
import com.example.EcoCompanion.entity.PollutionStats;
import com.example.EcoCompanion.exception.ApiException;
import com.example.EcoCompanion.exception.ErrorCode;
import com.example.EcoCompanion.model.Utente;
import com.example.EcoCompanion.repository.EventoRepository;
import com.example.EcoCompanion.repository.PollutionRepository;
import com.example.EcoCompanion.repository.UtenteRepository;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Rilevamenti di inquinamento e punti collegati: moltiplicatore evento (88), tetto giornaliero
 * (22), bonus streak (23), livelli (24), audit (20), badge (81) e feed (84).
 */
@Service
public class PollutionService {

  private final PollutionRepository pollutionRepository;
  private final UtenteRepository utenteRepository;
  private final PuntiService puntiService;
  private final MovimentoPuntiService movimentoPuntiService;
  private final EventoRepository eventoRepository;
  private final GamificationService gamificationService;
  private final FeedService feedService;
  private final AuditService auditService;
  private final EcoProperties properties;

  public PollutionService(
      PollutionRepository pollutionRepository,
      UtenteRepository utenteRepository,
      PuntiService puntiService,
      MovimentoPuntiService movimentoPuntiService,
      EventoRepository eventoRepository,
      GamificationService gamificationService,
      FeedService feedService,
      AuditService auditService,
      EcoProperties properties) {
    this.pollutionRepository = pollutionRepository;
    this.utenteRepository = utenteRepository;
    this.puntiService = puntiService;
    this.movimentoPuntiService = movimentoPuntiService;
    this.eventoRepository = eventoRepository;
    this.gamificationService = gamificationService;
    this.feedService = feedService;
    this.auditService = auditService;
    this.properties = properties;
  }

  @Transactional
  public EsitoRilevamentoDTO registraRilevamento(
      String username, BigInteger co2, BigInteger energia, BigInteger rifiuti) {
    Utente utente = trovaUtente(username);
    PollutionData precedente =
        pollutionRepository.findByUtenteUsername(username).stream()
            .max(
                Comparator.comparing(
                    PollutionData::getTimestamp,
                    Comparator.nullsFirst(Comparator.naturalOrder())))
            .orElse(null);

    PollutionData nuovo =
        pollutionRepository.save(
            new PollutionData(utente, LocalDateTime.now(), co2, energia, rifiuti));

    int punti = puntiService.calcolaPunti(precedente, nuovo, moltiplicatoreCorrente());
    punti = applicaTettoGiornaliero(username, punti);
    if (punti > 0) {
      movimentoPuntiService.accredita(
          utente, punti, MovimentoPunti.TIPO_GUADAGNO, "Riduzione inquinamento");
    }

    int bonusStreak = aggiornaStreak(utente);
    if (bonusStreak > 0) {
      movimentoPuntiService.accredita(
          utente,
          bonusStreak,
          MovimentoPunti.TIPO_STREAK,
          "Bonus serie di " + utente.getStreakGiorni() + " giorni");
    }
    utenteRepository.save(utente);

    int totale = punti + bonusStreak;
    auditService.registra(username, "RILEVAMENTO", "Punti guadagnati: " + totale);
    if (totale > 0) {
      feedService.pubblica(
          utente,
          "GUADAGNO",
          utente.getUsername() + " ha guadagnato " + totale + " punti riducendo l'inquinamento");
    }
    gamificationService.verificaBadge(utente);

    return new EsitoRilevamentoDTO(
        PollutionDataDTO.da(nuovo),
        totale,
        utente.saldoPunti(),
        utente.getStreakGiorni(),
        utente.livelloNome());
  }

  /** Compatibilita' con la firma originale. */
  @Transactional
  public PollutionData addPollutionData(PollutionData pollutionData, String username) {
    EsitoRilevamentoDTO esito =
        registraRilevamento(
            username,
            pollutionData.getCo2Emissions(),
            pollutionData.getEnergyConsumption(),
            pollutionData.getWasteProduced());
    PollutionData salvato = new PollutionData();
    salvato.setId(esito.rilevamento().id());
    salvato.setTimestamp(esito.rilevamento().timestamp());
    salvato.setCo2Emissions(esito.rilevamento().co2Emissions());
    salvato.setEnergyConsumption(esito.rilevamento().energyConsumption());
    salvato.setWasteProduced(esito.rilevamento().wasteProduced());
    return salvato;
  }

  public List<PollutionData> getPollutionData(String username) {
    return pollutionRepository.findByUtenteUsernameOrderByTimestampAsc(username);
  }

  /**
   * Import CSV (voce 28). Formato atteso, con o senza intestazione: co2,energia,rifiuti (interi).
   * Le righe non valide vengono scartate e conteggiate; tetto giornaliero e streak si applicano
   * come per i rilevamenti manuali.
   */
  @Transactional
  public ImportCsvDTO importaCsv(String username, InputStream input) {
    int importate = 0;
    int scartate = 0;
    int puntiTotali = 0;
    try (BufferedReader reader =
        new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
      String riga;
      boolean primaRiga = true;
      while ((riga = reader.readLine()) != null) {
        String pulita = riga.trim();
        if (pulita.isEmpty()) {
          continue;
        }
        String[] colonne = pulita.split("[;,]");
        if (primaRiga && colonne.length > 0 && !colonne[0].trim().matches("-?\\d+")) {
          primaRiga = false;
          continue; // intestazione
        }
        primaRiga = false;
        try {
          if (colonne.length < 3) {
            throw new NumberFormatException("colonne insufficienti");
          }
          BigInteger co2 = new BigInteger(colonne[0].trim());
          BigInteger energia = new BigInteger(colonne[1].trim());
          BigInteger rifiuti = new BigInteger(colonne[2].trim());
          if (co2.signum() < 0 || energia.signum() < 0 || rifiuti.signum() < 0) {
            throw new NumberFormatException("valori negativi");
          }
          EsitoRilevamentoDTO esito = registraRilevamento(username, co2, energia, rifiuti);
          puntiTotali += esito.puntiGuadagnati();
          importate++;
        } catch (NumberFormatException e) {
          scartate++;
        }
      }
    } catch (IOException e) {
      throw new ApiException(
          HttpStatus.BAD_REQUEST, ErrorCode.VALIDAZIONE, "File CSV non leggibile");
    }
    auditService.registra(
        username, "IMPORT_CSV", "Righe importate: " + importate + ", scartate: " + scartate);
    return new ImportCsvDTO(importate, scartate, puntiTotali);
  }

  public PollutionStatsDTO statistiche(String username) {
    List<PollutionData> dati = pollutionRepository.findByUtenteUsername(username);
    BigInteger totaleCo2 = BigInteger.ZERO;
    BigInteger totaleEnergia = BigInteger.ZERO;
    BigInteger totaleRifiuti = BigInteger.ZERO;
    for (PollutionData dato : dati) {
      if (dato.getCo2Emissions() != null) {
        totaleCo2 = totaleCo2.add(dato.getCo2Emissions());
      }
      if (dato.getEnergyConsumption() != null) {
        totaleEnergia = totaleEnergia.add(dato.getEnergyConsumption());
      }
      if (dato.getWasteProduced() != null) {
        totaleRifiuti = totaleRifiuti.add(dato.getWasteProduced());
      }
    }
    int n = dati.size();
    return new PollutionStatsDTO(
        n,
        totaleCo2,
        totaleEnergia,
        totaleRifiuti,
        n == 0 ? 0 : totaleCo2.doubleValue() / n,
        n == 0 ? 0 : totaleEnergia.doubleValue() / n,
        n == 0 ? 0 : totaleRifiuti.doubleValue() / n);
  }

  /** Compatibilita' con la firma originale, con totali e medie impostati correttamente. */
  public PollutionStats calculateStats(String username) {
    PollutionStatsDTO dto = statistiche(username);
    PollutionStats stats = new PollutionStats();
    stats.setTotalCO2(dto.totaleCo2());
    stats.setTotalEnergy(dto.totaleEnergia());
    stats.setTotalWaste(dto.totaleRifiuti());
    stats.setAverageCo2(BigInteger.valueOf(Math.round(dto.mediaCo2())));
    stats.setAverageEnergy(BigInteger.valueOf(Math.round(dto.mediaEnergia())));
    stats.setAverageWaste(BigInteger.valueOf(Math.round(dto.mediaRifiuti())));
    return stats;
  }

  /** Moltiplicatore dell'evento in corso, o quello base configurato. */
  public double moltiplicatoreCorrente() {
    LocalDateTime adesso = LocalDateTime.now();
    double daEvento =
        eventoRepository
            .findByAttivoTrueAndInizioLessThanEqualAndFineGreaterThanEqual(adesso, adesso)
            .stream()
            .mapToDouble(Evento::getMoltiplicatore)
            .max()
            .orElse(0);
    return Math.max(properties.getPunti().getEventoMoltiplicatore(), daEvento);
  }

  private int applicaTettoGiornaliero(String username, int punti) {
    if (punti <= 0) {
      return 0;
    }
    LocalDate oggi = LocalDate.now();
    long giaGuadagnati =
        movimentoPuntiService.puntiGuadagnatiTra(
            username, oggi.atStartOfDay(), oggi.plusDays(1).atStartOfDay());
    long residuo = properties.getPunti().getTettoGiornaliero() - giaGuadagnati;
    return (int) Math.max(0, Math.min(punti, residuo));
  }

  /** Aggiorna la serie di giorni consecutivi e ritorna l'eventuale bonus (una volta al giorno). */
  private int aggiornaStreak(Utente utente) {
    LocalDate oggi = LocalDate.now();
    LocalDate ultimo = utente.getUltimoRilevamento();
    if (oggi.equals(ultimo)) {
      return 0;
    }
    if (ultimo != null && ultimo.equals(oggi.minusDays(1))) {
      utente.setStreakGiorni(utente.getStreakGiorni() + 1);
    } else {
      utente.setStreakGiorni(1);
    }
    utente.setUltimoRilevamento(oggi);
    if (utente.getStreakGiorni() >= properties.getPunti().getStreakGiorniSoglia()) {
      return applicaTettoGiornaliero(utente.getUsername(), properties.getPunti().getStreakBonus());
    }
    return 0;
  }

  private Utente trovaUtente(String username) {
    return utenteRepository
        .findByUsername(username)
        .orElseThrow(() -> ApiException.nonTrovato("Utente non trovato"));
  }
}
