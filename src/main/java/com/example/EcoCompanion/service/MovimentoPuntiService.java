package com.example.EcoCompanion.service;

import com.example.EcoCompanion.config.EcoProperties;
import com.example.EcoCompanion.entity.MovimentoPunti;
import com.example.EcoCompanion.model.Utente;
import com.example.EcoCompanion.repository.MovimentoPuntiRepository;
import com.example.EcoCompanion.repository.UtenteRepository;
import java.time.LocalDateTime;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Registra ogni movimento punti e aggiorna saldo, totale guadagnato e livello numerico. I guadagni
 * portano la data di scadenza (voce 34). Ogni movimento invalida la cache della classifica.
 */
@Service
public class MovimentoPuntiService {

  private final MovimentoPuntiRepository movimentoRepository;
  private final UtenteRepository utenteRepository;
  private final EcoProperties properties;

  public MovimentoPuntiService(
      MovimentoPuntiRepository movimentoRepository,
      UtenteRepository utenteRepository,
      EcoProperties properties) {
    this.movimentoRepository = movimentoRepository;
    this.utenteRepository = utenteRepository;
    this.properties = properties;
  }

  /** Accredita punti: saldo, totale storico, livello e movimento con scadenza. */
  @Transactional
  @CacheEvict(value = "classifica", allEntries = true)
  public MovimentoPunti accredita(Utente utente, int punti, String tipo, String descrizione) {
    if (punti <= 0) {
      return null;
    }
    utente.setPuntiEcologici(utente.saldoPunti() + punti);
    utente.setPuntiTotaliGuadagnati(utente.getPuntiTotaliGuadagnati() + punti);
    utente.setLivello(1 + utente.getPuntiTotaliGuadagnati() / 500);
    utenteRepository.save(utente);
    MovimentoPunti movimento = new MovimentoPunti(utente, tipo, punti, descrizione);
    movimento.setScadenzaPunti(
        LocalDateTime.now().plusMonths(properties.getPremi().getScadenzaPuntiMesi()));
    return movimentoRepository.save(movimento);
  }

  /** Addebita punti gia' verificati disponibili: saldo e movimento negativo. */
  @Transactional
  @CacheEvict(value = "classifica", allEntries = true)
  public MovimentoPunti addebita(Utente utente, int punti, String tipo, String descrizione) {
    utente.setPuntiEcologici(Math.max(0, utente.saldoPunti() - punti));
    utenteRepository.save(utente);
    return movimentoRepository.save(new MovimentoPunti(utente, tipo, -punti, descrizione));
  }

  /**
   * Registra solo il movimento, senza toccare il saldo: usato quando saldo/stock sono gia' stati
   * aggiornati con query atomiche (riscatto premio).
   */
  @Transactional
  @CacheEvict(value = "classifica", allEntries = true)
  public MovimentoPunti registra(Utente utente, int puntiConSegno, String tipo, String descrizione) {
    MovimentoPunti movimento = new MovimentoPunti(utente, tipo, puntiConSegno, descrizione);
    if (puntiConSegno > 0) {
      movimento.setScadenzaPunti(
          LocalDateTime.now().plusMonths(properties.getPremi().getScadenzaPuntiMesi()));
    }
    return movimentoRepository.save(movimento);
  }

  public long puntiGuadagnatiTra(String username, LocalDateTime da, LocalDateTime a) {
    return movimentoRepository.sommaGuadagni(username, da, a);
  }
}
