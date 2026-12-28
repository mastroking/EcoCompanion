package com.example.EcoCompanion.service;

import com.example.EcoCompanion.DTO.GamificationDTO.BadgeDTO;
import com.example.EcoCompanion.DTO.GamificationDTO.ClassificaSfidaEntryDTO;
import com.example.EcoCompanion.DTO.GamificationDTO.SfidaDTO;
import com.example.EcoCompanion.DTO.GamificationDTO.SfidaRequestDTO;
import com.example.EcoCompanion.DTO.GamificationDTO.TeamDTO;
import com.example.EcoCompanion.entity.Badge;
import com.example.EcoCompanion.entity.MovimentoPunti;
import com.example.EcoCompanion.entity.PartecipazioneSfida;
import com.example.EcoCompanion.entity.Sfida;
import com.example.EcoCompanion.entity.UtenteBadge;
import com.example.EcoCompanion.exception.ApiException;
import com.example.EcoCompanion.exception.ErrorCode;
import com.example.EcoCompanion.model.Utente;
import com.example.EcoCompanion.repository.BadgeRepository;
import com.example.EcoCompanion.repository.MovimentoPuntiRepository;
import com.example.EcoCompanion.repository.PartecipazioneSfidaRepository;
import com.example.EcoCompanion.repository.PollutionRepository;
import com.example.EcoCompanion.repository.QuizRispostaRepository;
import com.example.EcoCompanion.repository.RiscattoRepository;
import com.example.EcoCompanion.repository.SfidaRepository;
import com.example.EcoCompanion.repository.UtenteBadgeRepository;
import com.example.EcoCompanion.repository.UtenteRepository;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Badge (81), sfide (82) e team (83). */
@Service
public class GamificationService {

  private final BadgeRepository badgeRepository;
  private final UtenteBadgeRepository utenteBadgeRepository;
  private final SfidaRepository sfidaRepository;
  private final PartecipazioneSfidaRepository partecipazioneRepository;
  private final UtenteRepository utenteRepository;
  private final RiscattoRepository riscattoRepository;
  private final PollutionRepository pollutionRepository;
  private final QuizRispostaRepository quizRispostaRepository;
  private final MovimentoPuntiRepository movimentoRepository;
  private final FeedService feedService;

  public GamificationService(
      BadgeRepository badgeRepository,
      UtenteBadgeRepository utenteBadgeRepository,
      SfidaRepository sfidaRepository,
      PartecipazioneSfidaRepository partecipazioneRepository,
      UtenteRepository utenteRepository,
      RiscattoRepository riscattoRepository,
      PollutionRepository pollutionRepository,
      QuizRispostaRepository quizRispostaRepository,
      MovimentoPuntiRepository movimentoRepository,
      FeedService feedService) {
    this.badgeRepository = badgeRepository;
    this.utenteBadgeRepository = utenteBadgeRepository;
    this.sfidaRepository = sfidaRepository;
    this.partecipazioneRepository = partecipazioneRepository;
    this.utenteRepository = utenteRepository;
    this.riscattoRepository = riscattoRepository;
    this.pollutionRepository = pollutionRepository;
    this.quizRispostaRepository = quizRispostaRepository;
    this.movimentoRepository = movimentoRepository;
    this.feedService = feedService;
  }

  /**
   * Controlla le regole badge e assegna quelli nuovi. Chiamato dopo guadagni, riscatti e donazioni;
   * non fa fallire l'operazione principale.
   */
  @Transactional
  public List<Badge> verificaBadge(Utente utente) {
    List<Badge> nuovi = new ArrayList<>();
    for (Badge badge : badgeRepository.findAll()) {
      if (utenteBadgeRepository.existsByUtenteIdAndBadgeId(utente.getId(), badge.getId())) {
        continue;
      }
      if (condizioneSoddisfatta(badge, utente)) {
        utenteBadgeRepository.save(new UtenteBadge(utente, badge));
        nuovi.add(badge);
        feedService.pubblica(
            utente, "BADGE", utente.getUsername() + " ha sbloccato il badge " + badge.getNome());
      }
    }
    return nuovi;
  }

  private boolean condizioneSoddisfatta(Badge badge, Utente utente) {
    return switch (badge.getCodice()) {
      case "PRIMO_RILEVAMENTO" ->
          !pollutionRepository.findByUtenteUsername(utente.getUsername()).isEmpty();
      case "PRIMO_RISCATTO" -> riscattoRepository.countByUtenteUsername(utente.getUsername()) >= 1;
      case "PUNTI_100", "PUNTI_500", "PUNTI_1000" ->
          utente.getPuntiTotaliGuadagnati() >= badge.getSoglia();
      case "STREAK_7" -> utente.getStreakGiorni() >= Math.max(1, badge.getSoglia());
      case "DONATORE" ->
          movimentoRepository.findByUtenteUsernameOrderByTimestampDesc(utente.getUsername())
              .stream()
              .anyMatch(m -> MovimentoPunti.TIPO_DONAZIONE.equals(m.getTipo()));
      case "QUIZ_10" ->
          quizRispostaRepository.countByUtenteUsernameAndCorrettaTrue(utente.getUsername())
              >= Math.max(1, badge.getSoglia());
      default -> false;
    };
  }

  public List<BadgeDTO> badgeUtente(String username) {
    Map<Long, LocalDateTime> ottenuti = new HashMap<>();
    utenteBadgeRepository
        .findByUtenteUsername(username)
        .forEach(ub -> ottenuti.put(ub.getBadge().getId(), ub.getOttenutoIl()));
    return badgeRepository.findAll().stream()
        .map(badge -> BadgeDTO.da(badge, ottenuti.get(badge.getId())))
        .toList();
  }

  @Transactional
  public SfidaDTO creaSfida(String username, SfidaRequestDTO richiesta) {
    Sfida sfida =
        sfidaRepository.save(
            new Sfida(
                richiesta.nome(),
                richiesta.descrizione(),
                richiesta.obiettivoPunti(),
                username,
                richiesta.scadenza()));
    Utente creatore = trovaUtente(username);
    partecipazioneRepository.save(new PartecipazioneSfida(sfida, creatore));
    return SfidaDTO.da(sfida, 1, true);
  }

  public List<SfidaDTO> sfide(String username) {
    return sfidaRepository.findAllByOrderByCreataIlDesc().stream()
        .map(
            sfida ->
                SfidaDTO.da(
                    sfida,
                    partecipazioneRepository.countBySfidaId(sfida.getId()),
                    partecipazioneRepository.existsBySfidaIdAndUtenteUsername(
                        sfida.getId(), username)))
        .toList();
  }

  @Transactional
  public SfidaDTO partecipa(String username, Long sfidaId) {
    Sfida sfida =
        sfidaRepository
            .findById(sfidaId)
            .orElseThrow(() -> ApiException.nonTrovato("Sfida non trovata"));
    if (!partecipazioneRepository.existsBySfidaIdAndUtenteUsername(sfidaId, username)) {
      partecipazioneRepository.save(new PartecipazioneSfida(sfida, trovaUtente(username)));
    }
    return SfidaDTO.da(sfida, partecipazioneRepository.countBySfidaId(sfidaId), true);
  }

  /** Classifica della sfida: punti guadagnati da ciascun partecipante dall'iscrizione. */
  public List<ClassificaSfidaEntryDTO> classificaSfida(Long sfidaId) {
    Sfida sfida =
        sfidaRepository
            .findById(sfidaId)
            .orElseThrow(() -> ApiException.nonTrovato("Sfida non trovata"));
    List<Map.Entry<String, Long>> punteggi = new ArrayList<>();
    for (PartecipazioneSfida partecipazione : partecipazioneRepository.findBySfidaId(sfidaId)) {
      String username = partecipazione.getUtente().getUsername();
      long punti =
          movimentoRepository.sommaGuadagni(
              username, partecipazione.getIscrittoIl(), LocalDateTime.now().plusMinutes(1));
      punteggi.add(Map.entry(username, punti));
    }
    punteggi.sort(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder()));
    List<ClassificaSfidaEntryDTO> classifica = new ArrayList<>();
    for (int i = 0; i < punteggi.size(); i++) {
      Map.Entry<String, Long> entry = punteggi.get(i);
      classifica.add(
          new ClassificaSfidaEntryDTO(
              i + 1, entry.getKey(), entry.getValue(), entry.getValue() >= sfida.getObiettivoPunti()));
    }
    return classifica;
  }

  /** Unisce l'utente al team con quel nome, creandolo se non esiste (voce 83). */
  @Transactional
  public Utente uniscitiTeam(String username, String nomeTeam) {
    Utente utente = trovaUtente(username);
    String nome = nomeTeam.trim();
    Long teamId =
        utenteRepository.findByNomeTeamIsNotNull().stream()
            .filter(u -> nome.equalsIgnoreCase(u.getNomeTeam()) && u.getTeamId() != null)
            .map(Utente::getTeamId)
            .findFirst()
            .orElseGet(
                () -> {
                  java.util.Set<Long> esistenti =
                      utenteRepository.findByNomeTeamIsNotNull().stream()
                          .map(Utente::getTeamId)
                          .filter(id -> id != null)
                          .collect(java.util.stream.Collectors.toSet());
                  long candidato = System.currentTimeMillis();
                  while (esistenti.contains(candidato)) {
                    candidato++;
                  }
                  return candidato;
                });
    utente.setNomeTeam(nome);
    utente.setTeamId(teamId);
    return utenteRepository.save(utente);
  }

  public List<TeamDTO> classificaTeam() {
    Map<String, List<Utente>> perTeam = new HashMap<>();
    utenteRepository
        .findByNomeTeamIsNotNull()
        .forEach(u -> perTeam.computeIfAbsent(u.getNomeTeam(), k -> new ArrayList<>()).add(u));
    return perTeam.entrySet().stream()
        .map(
            entry -> {
              List<Utente> membri = entry.getValue();
              long totale = membri.stream().mapToLong(Utente::saldoPunti).sum();
              Long teamId = membri.get(0).getTeamId();
              double media = membri.isEmpty() ? 0 : (double) totale / membri.size();
              return new TeamDTO(teamId, entry.getKey(), membri.size(), totale, media);
            })
        .sorted(Comparator.comparingLong(TeamDTO::puntiTotali).reversed())
        .toList();
  }

  private Utente trovaUtente(String username) {
    return utenteRepository
        .findByUsername(username)
        .orElseThrow(
            () ->
                new ApiException(
                    org.springframework.http.HttpStatus.NOT_FOUND,
                    ErrorCode.NON_TROVATO,
                    "Utente non trovato"));
  }
}
