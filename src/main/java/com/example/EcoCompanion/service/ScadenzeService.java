package com.example.EcoCompanion.service;

import com.example.EcoCompanion.entity.MovimentoPunti;
import com.example.EcoCompanion.entity.Riscatto;
import com.example.EcoCompanion.repository.MovimentoPuntiRepository;
import com.example.EcoCompanion.repository.RefreshTokenRepository;
import com.example.EcoCompanion.repository.RiscattoRepository;
import com.example.EcoCompanion.repository.TokenRevocatoRepository;
import com.example.EcoCompanion.repository.UtenteRepository;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Lavori giornalieri: scadenza punti dopo 12 mesi con avviso 30 giorni prima (voci 34, 86),
 * riscatti non ritirati scaduti (36) e pulizia token scaduti.
 *
 * <p>Nota sulla scadenza punti: i guadagni scadono per intero alla loro data; le spese non
 * consumano i lotti piu' vecchi (niente FIFO), quindi lo scalamento e' limitato al saldo corrente
 * per non andare mai in negativo.
 */
@Service
public class ScadenzeService {

  private static final Logger log = LoggerFactory.getLogger(ScadenzeService.class);
  private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

  private final MovimentoPuntiRepository movimentoRepository;
  private final RiscattoRepository riscattoRepository;
  private final UtenteRepository utenteRepository;
  private final RefreshTokenRepository refreshTokenRepository;
  private final TokenRevocatoRepository tokenRevocatoRepository;
  private final MovimentoPuntiService movimentoPuntiService;
  private final EmailService emailService;
  private final AuditService auditService;

  public ScadenzeService(
      MovimentoPuntiRepository movimentoRepository,
      RiscattoRepository riscattoRepository,
      UtenteRepository utenteRepository,
      RefreshTokenRepository refreshTokenRepository,
      TokenRevocatoRepository tokenRevocatoRepository,
      MovimentoPuntiService movimentoPuntiService,
      EmailService emailService,
      AuditService auditService) {
    this.movimentoRepository = movimentoRepository;
    this.riscattoRepository = riscattoRepository;
    this.utenteRepository = utenteRepository;
    this.refreshTokenRepository = refreshTokenRepository;
    this.tokenRevocatoRepository = tokenRevocatoRepository;
    this.movimentoPuntiService = movimentoPuntiService;
    this.emailService = emailService;
    this.auditService = auditService;
  }

  @Scheduled(cron = "0 30 3 * * *")
  @Transactional
  public void lavoroGiornaliero() {
    LocalDateTime adesso = LocalDateTime.now();
    avvisaPuntiInScadenza(adesso);
    scalaPuntiScaduti(adesso);
    scadiRiscatti(adesso);
    refreshTokenRepository.eliminaScaduti(adesso);
    tokenRevocatoRepository.eliminaScaduti(adesso);
  }

  private void avvisaPuntiInScadenza(LocalDateTime adesso) {
    List<MovimentoPunti> inScadenza =
        movimentoRepository
            .findByScadenzaPuntiBetweenAndScadenzaProcessataFalseAndAvvisoScadenzaInviatoFalseAndPuntiGreaterThan(
                adesso, adesso.plusDays(30), 0);
    Map<Long, Integer> puntiPerUtente = new HashMap<>();
    Map<Long, LocalDateTime> primaScadenza = new HashMap<>();
    for (MovimentoPunti movimento : inScadenza) {
      Long utenteId = movimento.getUtente().getId();
      puntiPerUtente.merge(utenteId, movimento.getPunti(), Integer::sum);
      primaScadenza.merge(
          utenteId, movimento.getScadenzaPunti(), (a, b) -> a.isBefore(b) ? a : b);
      movimento.setAvvisoScadenzaInviato(true);
      movimentoRepository.save(movimento);
    }
    puntiPerUtente.forEach(
        (utenteId, punti) ->
            utenteRepository
                .findById(utenteId)
                .ifPresent(
                    utente ->
                        emailService.inviaAvvisoScadenzaPunti(
                            utente.getEmail(),
                            punti,
                            primaScadenza.get(utenteId).format(FORMATO_DATA))));
  }

  private void scalaPuntiScaduti(LocalDateTime adesso) {
    List<MovimentoPunti> scaduti =
        movimentoRepository
            .findByScadenzaPuntiBeforeAndScadenzaProcessataFalseAndPuntiGreaterThan(adesso, 0);
    Map<Long, Integer> puntiPerUtente = new HashMap<>();
    for (MovimentoPunti movimento : scaduti) {
      puntiPerUtente.merge(movimento.getUtente().getId(), movimento.getPunti(), Integer::sum);
      movimento.setScadenzaProcessata(true);
      movimentoRepository.save(movimento);
    }
    puntiPerUtente.forEach(
        (utenteId, puntiScaduti) ->
            utenteRepository
                .findById(utenteId)
                .ifPresent(
                    utente -> {
                      int daScalare = Math.min(utente.saldoPunti(), puntiScaduti);
                      if (daScalare > 0) {
                        movimentoPuntiService.addebita(
                            utente,
                            daScalare,
                            MovimentoPunti.TIPO_SCADENZA,
                            "Punti scaduti dopo 12 mesi");
                        auditService.registra(
                            utente.getUsername(), "PUNTI_SCADUTI", daScalare + " punti scalati");
                      }
                    }));
  }

  private void scadiRiscatti(LocalDateTime adesso) {
    List<Riscatto> scaduti =
        riscattoRepository.findByStatoAndScadenzaRitiroBefore(Riscatto.STATO_IN_ATTESA, adesso);
    for (Riscatto riscatto : scaduti) {
      riscatto.setStato(Riscatto.STATO_SCADUTO);
      riscattoRepository.save(riscatto);
    }
    if (!scaduti.isEmpty()) {
      log.info("Riscatti scaduti senza ritiro: {}", scaduti.size());
    }
  }
}
