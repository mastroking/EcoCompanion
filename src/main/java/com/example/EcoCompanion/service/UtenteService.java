package com.example.EcoCompanion.service;

import com.example.EcoCompanion.DTO.RegistrationRequestDTO;
import com.example.EcoCompanion.config.EcoProperties;
import com.example.EcoCompanion.entity.MovimentoPunti;
import com.example.EcoCompanion.exception.ApiException;
import com.example.EcoCompanion.exception.ErrorCode;
import com.example.EcoCompanion.model.Utente;
import com.example.EcoCompanion.repository.UtenteRepository;
import java.security.SecureRandom;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Registrazione utenti con codice invito personale e bonus invito (voce 90): chi invita guadagna i
 * punti configurati, chi si registra con un codice ne guadagna la meta'.
 */
@Service
public class UtenteService {

  private static final char[] ALFABETO_CODICE = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789".toCharArray();
  private static final SecureRandom RANDOM = new SecureRandom();

  private final UtenteRepository utenteRepository;
  private final PasswordEncoder passwordEncoder;
  private final MovimentoPuntiService movimentoPuntiService;
  private final EcoProperties properties;

  public UtenteService(
      UtenteRepository utenteRepository,
      PasswordEncoder passwordEncoder,
      MovimentoPuntiService movimentoPuntiService,
      EcoProperties properties) {
    this.utenteRepository = utenteRepository;
    this.passwordEncoder = passwordEncoder;
    this.movimentoPuntiService = movimentoPuntiService;
    this.properties = properties;
  }

  @Transactional
  public Utente registraNuovoUtente(RegistrationRequestDTO dto) {
    if (utenteRepository.findByEmail(dto.getEmail()).isPresent()) {
      throw new ApiException(
          HttpStatus.CONFLICT, ErrorCode.CONFLITTO, "Email già registrata.");
    }
    if (utenteRepository.findByUsername(dto.getUsername()).isPresent()) {
      throw new ApiException(
          HttpStatus.CONFLICT, ErrorCode.CONFLITTO, "Username già in uso.");
    }
    String codiceFiscale = dto.getCodiceFiscale().toUpperCase();
    if (utenteRepository.findByCodiceFiscale(codiceFiscale).isPresent()) {
      throw new ApiException(
          HttpStatus.CONFLICT, ErrorCode.CONFLITTO, "Codice Fiscale già registrato.");
    }

    Utente invitante = null;
    if (dto.getCodiceInvito() != null && !dto.getCodiceInvito().isBlank()) {
      invitante =
          utenteRepository
              .findByCodiceInvito(dto.getCodiceInvito().trim().toUpperCase())
              .orElseThrow(
                  () ->
                      new ApiException(
                          HttpStatus.BAD_REQUEST,
                          ErrorCode.VALIDAZIONE,
                          "Codice invito non valido."));
    }

    Utente nuovoUtente =
        new Utente(
            dto.getNome(),
            dto.getCognome(),
            dto.getDataNascita(),
            dto.getGenere(),
            codiceFiscale,
            dto.getEmail(),
            dto.getUsername(),
            passwordEncoder.encode(dto.getPassword()));
    nuovoUtente.setCodiceInvito(generaCodiceInvitoUnico());
    if (invitante != null) {
      nuovoUtente.setInvitatoDa(invitante.getUsername());
    }
    Utente salvato = utenteRepository.save(nuovoUtente);

    if (invitante != null) {
      int puntiInvito = properties.getInviti().getPuntiInvito();
      movimentoPuntiService.accredita(
          invitante,
          puntiInvito,
          MovimentoPunti.TIPO_INVITO,
          "Amico invitato: " + salvato.getUsername());
      movimentoPuntiService.accredita(
          salvato,
          Math.max(1, puntiInvito / 2),
          MovimentoPunti.TIPO_INVITO,
          "Bonus benvenuto con codice invito");
    }
    return salvato;
  }

  private String generaCodiceInvitoUnico() {
    for (int tentativo = 0; tentativo < 20; tentativo++) {
      StringBuilder codice = new StringBuilder("ECO-");
      for (int i = 0; i < 6; i++) {
        codice.append(ALFABETO_CODICE[RANDOM.nextInt(ALFABETO_CODICE.length)]);
      }
      if (utenteRepository.findByCodiceInvito(codice.toString()).isEmpty()) {
        return codice.toString();
      }
    }
    throw new IllegalStateException("Impossibile generare un codice invito unico");
  }

  public Optional<Utente> findByEmail(String email) {
    return utenteRepository.findByEmail(email);
  }

  public Utente trovaPerUsername(String username) {
    return utenteRepository
        .findByUsername(username)
        .orElseThrow(() -> ApiException.nonTrovato("Utente non trovato"));
  }
}
