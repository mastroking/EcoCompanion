package com.example.EcoCompanion.service;

import com.example.EcoCompanion.DTO.PuntiDTO.ClassificaEntryDTO;
import com.example.EcoCompanion.DTO.PuntiDTO.ConfrontoMediaDTO;
import com.example.EcoCompanion.DTO.PuntiDTO.MovimentoDTO;
import com.example.EcoCompanion.DTO.PuntiDTO.ObiettiviDTO;
import com.example.EcoCompanion.DTO.PuntiDTO.ObiettivoDTO;
import com.example.EcoCompanion.DTO.PuntiDTO.PaginaDTO;
import com.example.EcoCompanion.DTO.PuntiDTO.PuntoAndamentoDTO;
import com.example.EcoCompanion.config.EcoProperties;
import com.example.EcoCompanion.entity.MovimentoPunti;
import com.example.EcoCompanion.entity.PollutionData;
import com.example.EcoCompanion.exception.ApiException;
import com.example.EcoCompanion.model.Utente;
import com.example.EcoCompanion.repository.MovimentoPuntiRepository;
import com.example.EcoCompanion.repository.PollutionRepository;
import com.example.EcoCompanion.repository.RiscattoRepository;
import com.example.EcoCompanion.repository.UtenteRepository;
import java.math.BigInteger;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

/**
 * Saldo, storico, classifica (cache Caffeine, voce 57), obiettivi (25), andamento (26) e confronto
 * con la media (27). Lo storico usa i movimenti persistiti; per i dati precedenti alla tabella
 * movimenti ricade sulla ricostruzione da rilevamenti e riscatti. Le firme originali
 * saldo/storico/classifica restano per compatibilita' con i test esistenti.
 */
@Service
public class StoricoPuntiService {

  private final UtenteRepository utenteRepository;
  private final PollutionRepository pollutionRepository;
  private final RiscattoRepository riscattoRepository;
  private final PuntiService puntiService;
  private final MovimentoPuntiRepository movimentoRepository;
  private final EcoProperties properties;

  /** Costruttore originale (test esistenti): senza tabella movimenti ne' configurazione. */
  public StoricoPuntiService(
      UtenteRepository utenteRepository,
      PollutionRepository pollutionRepository,
      RiscattoRepository riscattoRepository,
      PuntiService puntiService) {
    this(utenteRepository, pollutionRepository, riscattoRepository, puntiService, null, new EcoProperties());
  }

  @Autowired
  public StoricoPuntiService(
      UtenteRepository utenteRepository,
      PollutionRepository pollutionRepository,
      RiscattoRepository riscattoRepository,
      PuntiService puntiService,
      MovimentoPuntiRepository movimentoRepository,
      EcoProperties properties) {
    this.utenteRepository = utenteRepository;
    this.pollutionRepository = pollutionRepository;
    this.riscattoRepository = riscattoRepository;
    this.puntiService = puntiService;
    this.movimentoRepository = movimentoRepository;
    this.properties = properties;
  }

  public Map<String, Object> saldo(String username) {
    Utente utente = trovaUtente(username);
    Map<String, Object> saldo = new HashMap<>();
    saldo.put("username", utente.getUsername());
    saldo.put("punti", utente.saldoPunti());
    saldo.put("livello", utente.getLivello() == null ? 1 : utente.getLivello());
    saldo.put("livelloNome", utente.livelloNome());
    saldo.put("puntiTotaliGuadagnati", utente.getPuntiTotaliGuadagnati());
    saldo.put("streakGiorni", utente.getStreakGiorni());
    return saldo;
  }

  public PaginaDTO<MovimentoDTO> storicoPaginato(String username, int page, int size) {
    if (movimentoRepository != null && movimentoRepository.existsByUtenteUsername(username)) {
      Page<MovimentoDTO> pagina =
          movimentoRepository
              .findByUtenteUsernameOrderByTimestampDesc(username, PageRequest.of(page, size))
              .map(MovimentoDTO::da);
      return PaginaDTO.da(pagina);
    }
    List<MovimentoDTO> ricostruito = storico(username).stream().map(MovimentoDTO::daMappa).toList();
    return PaginaDTO.daLista(ricostruito, page, size);
  }

  /** Storico ricostruito (compatibilita'): guadagni ricalcolati e riscatti. */
  public List<Map<String, Object>> storico(String username) {
    List<Map<String, Object>> movimenti = new ArrayList<>();
    List<PollutionData> rilevamenti =
        new ArrayList<>(pollutionRepository.findByUtenteUsername(username));
    rilevamenti.sort(
        Comparator.comparing(
            PollutionData::getTimestamp, Comparator.nullsFirst(Comparator.naturalOrder())));
    PollutionData precedente = null;
    for (PollutionData rilevamento : rilevamenti) {
      int guadagnati = puntiService.calcolaPunti(precedente, rilevamento);
      if (guadagnati > 0) {
        movimenti.add(
            movimento(
                MovimentoPunti.TIPO_GUADAGNO,
                guadagnati,
                "Riduzione inquinamento",
                rilevamento.getTimestamp()));
      }
      precedente = rilevamento;
    }
    riscattoRepository
        .findByUtenteUsernameOrderByTimestampDesc(username)
        .forEach(
            r ->
                movimenti.add(
                    movimento(
                        MovimentoPunti.TIPO_RISCATTO,
                        -r.getPuntiSpesi(),
                        "Premio: " + r.getPremio().getNome(),
                        r.getTimestamp())));
    movimenti.sort(
        Comparator.<Map<String, Object>, LocalDateTime>comparing(
                m -> (LocalDateTime) m.get("timestamp"),
                Comparator.nullsFirst(Comparator.naturalOrder()))
            .reversed());
    return movimenti;
  }

  /** Classifica paginata con cache; default top 10 come prima. */
  @Cacheable(value = "classifica", key = "#page + '-' + #size")
  public PaginaDTO<ClassificaEntryDTO> classificaPaginata(int page, int size) {
    Page<Utente> pagina =
        utenteRepository.findAllByOrderByPuntiEcologiciDesc(PageRequest.of(page, size));
    List<ClassificaEntryDTO> voci = new ArrayList<>();
    List<Utente> utenti = pagina.getContent();
    for (int i = 0; i < utenti.size(); i++) {
      voci.add(ClassificaEntryDTO.da(page * size + i + 1, utenti.get(i)));
    }
    return new PaginaDTO<>(
        voci, pagina.getNumber(), pagina.getSize(), pagina.getTotalElements(), pagina.getTotalPages());
  }

  /** Classifica top 10 (compatibilita'). */
  public List<Map<String, Object>> classifica() {
    List<Utente> migliori = utenteRepository.findTop10ByOrderByPuntiEcologiciDesc();
    List<Map<String, Object>> classifica = new ArrayList<>();
    for (int i = 0; i < migliori.size(); i++) {
      Utente utente = migliori.get(i);
      Map<String, Object> voce = new HashMap<>();
      voce.put("posizione", i + 1);
      voce.put("username", utente.getUsername());
      voce.put("punti", utente.saldoPunti());
      voce.put("livello", utente.getLivello() == null ? 1 : utente.getLivello());
      voce.put("livelloNome", utente.livelloNome());
      voce.put("urlAvatar", utente.getUrlAvatar());
      voce.put("nomeTeam", utente.getNomeTeam());
      classifica.add(voce);
    }
    return classifica;
  }

  /** Obiettivi settimanale e mensile con progresso (voce 25). */
  public ObiettiviDTO obiettivi(String username) {
    LocalDate oggi = LocalDate.now();
    LocalDate lunedi = oggi.with(DayOfWeek.MONDAY);
    long settimana =
        guadagniTra(username, lunedi.atStartOfDay(), oggi.plusDays(1).atStartOfDay());
    long mese =
        guadagniTra(
            username,
            oggi.withDayOfMonth(1).atStartOfDay(),
            oggi.plusDays(1).atStartOfDay());
    return new ObiettiviDTO(
        obiettivo("SETTIMANALE", properties.getPunti().getObiettivoSettimanale(), settimana),
        obiettivo("MENSILE", properties.getPunti().getObiettivoMensile(), mese));
  }

  private ObiettivoDTO obiettivo(String periodo, int obiettivo, long guadagnati) {
    double progresso = obiettivo <= 0 ? 100.0 : Math.min(100.0, guadagnati * 100.0 / obiettivo);
    return new ObiettivoDTO(periodo, obiettivo, guadagnati, progresso);
  }

  private long guadagniTra(String username, LocalDateTime da, LocalDateTime a) {
    if (movimentoRepository != null) {
      return movimentoRepository.sommaGuadagni(username, da, a);
    }
    return 0;
  }

  /** Serie temporale dei rilevamenti per il grafico andamento (voce 26). */
  public List<PuntoAndamentoDTO> andamento(String username) {
    return pollutionRepository.findByUtenteUsernameOrderByTimestampAsc(username).stream()
        .map(
            dato ->
                new PuntoAndamentoDTO(
                    dato.getTimestamp(),
                    dato.getCo2Emissions(),
                    dato.getEnergyConsumption(),
                    dato.getWasteProduced()))
        .toList();
  }

  /** Confronto anonimizzato: medie proprie contro medie aggregate degli altri (voce 27). */
  @org.springframework.transaction.annotation.Transactional(readOnly = true)
  public ConfrontoMediaDTO confrontoMedia(String username) {
    List<PollutionData> miei = pollutionRepository.findByUtenteUsername(username);
    List<PollutionData> altri =
        pollutionRepository.findAll().stream()
            .filter(dato -> dato.getUtente() == null || !username.equals(dato.getUtente().getUsername()))
            .toList();
    long utentiAltri =
        altri.stream()
            .map(dato -> dato.getUtente() == null ? null : dato.getUtente().getUsername())
            .filter(nome -> nome != null)
            .distinct()
            .count();
    return new ConfrontoMediaDTO(
        media(miei, PollutionData::getCo2Emissions),
        media(altri, PollutionData::getCo2Emissions),
        media(miei, PollutionData::getEnergyConsumption),
        media(altri, PollutionData::getEnergyConsumption),
        media(miei, PollutionData::getWasteProduced),
        media(altri, PollutionData::getWasteProduced),
        utentiAltri);
  }

  private double media(
      List<PollutionData> dati, java.util.function.Function<PollutionData, BigInteger> campo) {
    List<BigInteger> valori = dati.stream().map(campo).filter(v -> v != null).toList();
    if (valori.isEmpty()) {
      return 0;
    }
    return valori.stream().mapToDouble(BigInteger::doubleValue).average().orElse(0);
  }

  private Utente trovaUtente(String username) {
    return utenteRepository
        .findByUsername(username)
        .orElseThrow(() -> ApiException.nonTrovato("Utente non trovato"));
  }

  private Map<String, Object> movimento(
      String tipo, int punti, String descrizione, LocalDateTime timestamp) {
    Map<String, Object> movimento = new HashMap<>();
    movimento.put("tipo", tipo);
    movimento.put("punti", punti);
    movimento.put("descrizione", descrizione);
    movimento.put("timestamp", timestamp == null ? LocalDateTime.now() : timestamp);
    return movimento;
  }
}
