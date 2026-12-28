package com.example.EcoCompanion.service;

import com.example.EcoCompanion.DTO.PremioDTO.CausaDTO;
import com.example.EcoCompanion.DTO.PremioDTO.PremioCatalogoDTO;
import com.example.EcoCompanion.DTO.PuntiDTO.PaginaDTO;
import com.example.EcoCompanion.config.EcoProperties;
import com.example.EcoCompanion.entity.CausaDonazione;
import com.example.EcoCompanion.entity.MovimentoPunti;
import com.example.EcoCompanion.entity.Premio;
import com.example.EcoCompanion.entity.Riscatto;
import com.example.EcoCompanion.exception.ApiException;
import com.example.EcoCompanion.exception.ErrorCode;
import com.example.EcoCompanion.model.Utente;
import com.example.EcoCompanion.repository.CausaDonazioneRepository;
import com.example.EcoCompanion.repository.PremioRepository;
import com.example.EcoCompanion.repository.RiscattoRepository;
import com.example.EcoCompanion.repository.UtenteRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Catalogo, riscatti, carrello e donazioni (voci 31-40). Stock e saldo sono aggiornati con query
 * atomiche (32, 58); il catalogo e' in cache Caffeine (57) e viene invalidato a ogni riscatto o
 * modifica admin.
 */
@Service
public class PremioService {

  private static final char[] ALFABETO_CODICE = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789".toCharArray();
  private static final SecureRandom RANDOM = new SecureRandom();

  private final PremioRepository premioRepository;
  private final RiscattoRepository riscattoRepository;
  private final UtenteRepository utenteRepository;
  private final CausaDonazioneRepository causaRepository;
  private final MovimentoPuntiService movimentoPuntiService;
  private final GamificationService gamificationService;
  private final FeedService feedService;
  private final AuditService auditService;
  private final EmailService emailService;
  private final EcoProperties properties;
  private final ObjectProvider<PremioService> selfProvider;

  @PersistenceContext private EntityManager entityManager;

  public PremioService(
      PremioRepository premioRepository,
      RiscattoRepository riscattoRepository,
      UtenteRepository utenteRepository,
      CausaDonazioneRepository causaRepository,
      MovimentoPuntiService movimentoPuntiService,
      GamificationService gamificationService,
      FeedService feedService,
      AuditService auditService,
      EmailService emailService,
      EcoProperties properties,
      ObjectProvider<PremioService> selfProvider) {
    this.premioRepository = premioRepository;
    this.riscattoRepository = riscattoRepository;
    this.utenteRepository = utenteRepository;
    this.causaRepository = causaRepository;
    this.movimentoPuntiService = movimentoPuntiService;
    this.gamificationService = gamificationService;
    this.feedService = feedService;
    this.auditService = auditService;
    this.emailService = emailService;
    this.properties = properties;
    this.selfProvider = selfProvider;
  }

  /** Catalogo completo in cache; filtri e paginazione applicati sopra. */
  @Cacheable("catalogo")
  public List<PremioCatalogoDTO> catalogoCache() {
    return premioRepository.findByAttivoTrueOrderByCostoPuntiAsc().stream()
        .map(PremioCatalogoDTO::da)
        .toList();
  }

  public PaginaDTO<PremioCatalogoDTO> catalogo(
      String categoria, String partner, boolean soloDisponibili, int page, int size) {
    List<PremioCatalogoDTO> filtrati =
        selfProvider.getObject().catalogoCache().stream()
            .filter(p -> categoria == null || categoria.equalsIgnoreCase(p.categoria()))
            .filter(p -> partner == null || partner.equalsIgnoreCase(p.partner()))
            .filter(p -> !soloDisponibili || p.disponibile())
            .toList();
    return PaginaDTO.daLista(filtrati, page, size);
  }

  /** Compatibilita' con la firma originale. */
  public List<Premio> catalogo() {
    return premioRepository.findByAttivoTrueAndDisponibilitaGreaterThan(0);
  }

  @Transactional
  @CacheEvict(value = {"catalogo", "classifica"}, allEntries = true)
  public Riscatto riscatta(String username, Long premioId) {
    Utente utente = trovaUtente(username);
    Premio premio =
        premioRepository
            .findById(premioId)
            .orElseThrow(() -> ApiException.nonTrovato("Premio non trovato"));

    // Prima lo stock atomico: se esaurito/inattivo/fuori periodo, nessun addebito.
    if (premioRepository.decrementaStock(premioId, LocalDateTime.now()) == 0) {
      throw ApiException.conflitto(
          ErrorCode.PREMIO_NON_DISPONIBILE, "Premio non disponibile o esaurito");
    }
    // Poi il saldo atomico: se insufficiente, la transazione annulla anche lo stock.
    if (utenteRepository.decrementaPunti(utente.getId(), premio.getCostoPunti()) == 0) {
      throw ApiException.conflitto(ErrorCode.PUNTI_INSUFFICIENTI, "Punti insufficienti");
    }
    // Riallinea le copie in memoria (versione inclusa) con gli aggiornamenti atomici:
    // senza refresh, il flush finale fallirebbe per lock ottimistico.
    entityManager.refresh(premio);
    entityManager.refresh(utente);

    Riscatto riscatto = new Riscatto(utente, premio, premio.getCostoPunti());
    riscatto.setCodice(generaCodiceUnico());
    riscatto.setScadenzaRitiro(
        LocalDateTime.now().plusDays(properties.getPremi().getGiorniScadenzaRitiro()));
    Riscatto salvato = riscattoRepository.save(riscatto);

    movimentoPuntiService.registra(
        utente,
        -premio.getCostoPunti(),
        MovimentoPunti.TIPO_RISCATTO,
        "Premio: " + premio.getNome());
    auditService.registra(
        username,
        "RISCATTO",
        "Premio " + premio.getNome() + " (" + premio.getCostoPunti() + " punti), codice "
            + salvato.getCodice());
    emailService.inviaConfermaRiscatto(
        utente.getEmail(), premio.getNome(), salvato.getCodice(), premio.getCostoPunti());
    feedService.pubblica(
        utente, "RISCATTO", utente.getUsername() + " ha riscattato " + premio.getNome());
    gamificationService.verificaBadge(utente);
    return salvato;
  }

  /** Carrello (voce 40): tutti i riscatti in un'unica transazione, o nessuno. */
  @Transactional
  @CacheEvict(value = {"catalogo", "classifica"}, allEntries = true)
  public List<Riscatto> riscattaCarrello(String username, List<Long> premioIds) {
    List<Riscatto> riscatti = new ArrayList<>();
    for (Long premioId : premioIds) {
      riscatti.add(riscatta(username, premioId));
    }
    return riscatti;
  }

  /** Donazione punti a una causa ambientale (voce 39). */
  @Transactional
  @CacheEvict(value = "classifica", allEntries = true)
  public CausaDTO dona(String username, Long causaId, int punti) {
    Utente utente = trovaUtente(username);
    CausaDonazione causa =
        causaRepository
            .findById(causaId)
            .filter(CausaDonazione::isAttiva)
            .orElseThrow(() -> ApiException.nonTrovato("Causa non trovata"));
    if (utenteRepository.decrementaPunti(utente.getId(), punti) == 0) {
      throw ApiException.conflitto(ErrorCode.PUNTI_INSUFFICIENTI, "Punti insufficienti");
    }
    entityManager.refresh(utente);
    causa.setPuntiDonatiTotali(causa.getPuntiDonatiTotali() + punti);
    causaRepository.save(causa);
    movimentoPuntiService.registra(
        utente, -punti, MovimentoPunti.TIPO_DONAZIONE, "Donazione: " + causa.getNome());
    auditService.registra(username, "DONAZIONE", punti + " punti a " + causa.getNome());
    feedService.pubblica(
        utente,
        "DONAZIONE",
        utente.getUsername() + " ha donato " + punti + " punti a " + causa.getNome());
    gamificationService.verificaBadge(utente);
    return CausaDTO.da(causa);
  }

  public List<CausaDTO> cause() {
    return causaRepository.findByAttivaTrueOrderByNomeAsc().stream().map(CausaDTO::da).toList();
  }

  @Transactional(readOnly = true)
  public List<Riscatto> mieiRiscatti(String username) {
    return riscattoRepository.findByUtenteUsernameOrderByTimestampDesc(username);
  }

  @Transactional(readOnly = true)
  public Riscatto riscattoDi(String username, Long riscattoId) {
    return riscattoRepository
        .findByIdAndUtenteUsername(riscattoId, username)
        .orElseThrow(() -> ApiException.nonTrovato("Riscatto non trovato"));
  }

  private String generaCodiceUnico() {
    for (int tentativo = 0; tentativo < 20; tentativo++) {
      StringBuilder codice = new StringBuilder("ECO-");
      for (int i = 0; i < 8; i++) {
        codice.append(ALFABETO_CODICE[RANDOM.nextInt(ALFABETO_CODICE.length)]);
      }
      if (!riscattoRepository.existsByCodice(codice.toString())) {
        return codice.toString();
      }
    }
    throw new ApiException(
        HttpStatus.INTERNAL_SERVER_ERROR,
        ErrorCode.ERRORE_INTERNO,
        "Impossibile generare il codice riscatto");
  }

  private Utente trovaUtente(String username) {
    return utenteRepository
        .findByUsername(username)
        .orElseThrow(() -> ApiException.nonTrovato("Utente non trovato"));
  }
}
