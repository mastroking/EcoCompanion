package com.example.EcoCompanion.config;

import com.example.EcoCompanion.entity.Badge;
import com.example.EcoCompanion.entity.CausaDonazione;
import com.example.EcoCompanion.entity.Evento;
import com.example.EcoCompanion.entity.Premio;
import com.example.EcoCompanion.model.Ruolo;
import com.example.EcoCompanion.model.Utente;
import com.example.EcoCompanion.repository.BadgeRepository;
import com.example.EcoCompanion.repository.CausaDonazioneRepository;
import com.example.EcoCompanion.repository.EventoRepository;
import com.example.EcoCompanion.repository.PremioRepository;
import com.example.EcoCompanion.repository.UtenteRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Dati iniziali: premi con categorie/immagini/partner (31, 35, 38), cause donazione (39), badge
 * (81) ed evento di esempio (88). In profilo dev, se DEMO_PASSWORD / ADMIN_PASSWORD sono impostate,
 * crea anche utente demo e admin: nessuna password e' scritta nel codice.
 */
@Configuration
public class PremiSeedConfig {

  private static final Logger log = LoggerFactory.getLogger(PremiSeedConfig.class);

  @Bean
  CommandLineRunner seedCatalogo(
      PremioRepository premioRepository,
      CausaDonazioneRepository causaRepository,
      BadgeRepository badgeRepository,
      EventoRepository eventoRepository) {
    return args -> {
      if (premioRepository.count() == 0) {
        LocalDateTime adesso = LocalDateTime.now();
        Premio stagionale =
            new Premio(
                "Edizione speciale Settimana della Terra",
                "Kit semina limitato, solo durante l'evento",
                300,
                10,
                "Verde",
                "/images/premio-pianta.svg",
                "EcoPartner");
        stagionale.setValidoDa(adesso.minusDays(1));
        stagionale.setValidoA(adesso.plusDays(30));
        premioRepository.saveAll(
            List.of(
                new Premio(
                    "Borraccia in acciaio",
                    "Borraccia riutilizzabile da 750 ml",
                    100,
                    20,
                    "Casa",
                    "/images/premio-borraccia.svg",
                    "EcoPartner"),
                new Premio(
                    "Buono spesa 5 euro",
                    "Buono da usare in negozi convenzionati",
                    250,
                    10,
                    "Buoni",
                    "/images/premio-buono.svg",
                    "Negozio Verde"),
                new Premio(
                    "Pianta da balcone",
                    "Pianta aromatica in vaso",
                    150,
                    15,
                    "Verde",
                    "/images/premio-pianta.svg",
                    "Vivaio Sole"),
                new Premio(
                    "Biglietto trasporto pubblico",
                    "Abbonamento giornaliero ai mezzi pubblici",
                    200,
                    30,
                    "Mobilità",
                    "/images/premio-trasporto.svg",
                    "Trasporti Città"),
                new Premio(
                    "Kit risparmio energetico",
                    "Lampadine LED e multipresa con interruttore",
                    400,
                    5,
                    "Casa",
                    "/images/premio-kit.svg",
                    "EcoPartner"),
                stagionale));
      }
      if (causaRepository.count() == 0) {
        causaRepository.saveAll(
            List.of(
                new CausaDonazione(
                    "Pianta un albero", "Ogni 100 punti donati finanziano un nuovo albero"),
                new CausaDonazione(
                    "Pulizia delle spiagge", "Giornate di pulizia di spiagge e fiumi"),
                new CausaDonazione(
                    "Energia rinnovabile per la comunità",
                    "Pannelli solari per edifici pubblici")));
      }
      if (badgeRepository.count() == 0) {
        badgeRepository.saveAll(
            List.of(
                new Badge(
                    "PRIMO_RILEVAMENTO",
                    "Primo passo",
                    "Hai registrato il primo rilevamento",
                    "🌱",
                    1),
                new Badge(
                    "PRIMO_RISCATTO", "Primo premio", "Hai riscattato il primo premio", "🎁", 1),
                new Badge("PUNTI_100", "100 punti", "Hai guadagnato 100 punti totali", "⭐", 100),
                new Badge(
                    "PUNTI_500", "500 punti", "Hai guadagnato 500 punti totali", "🌟", 500),
                new Badge(
                    "PUNTI_1000", "1000 punti", "Hai guadagnato 1000 punti totali", "🏆", 1000),
                new Badge(
                    "STREAK_7",
                    "Settimana verde",
                    "Rilevamenti per 7 giorni di fila",
                    "🔥",
                    7),
                new Badge("DONATORE", "Cuore verde", "Hai donato punti a una causa", "💚", 1),
                new Badge(
                    "QUIZ_10",
                    "Esperto ambientale",
                    "10 risposte corrette al quiz",
                    "🧠",
                    10)));
      }
      if (eventoRepository.count() == 0) {
        LocalDateTime adesso = LocalDateTime.now();
        eventoRepository.save(
            new Evento(
                "Settimana della Terra",
                "Punti doppi per ogni riduzione durante l'evento",
                adesso.minusDays(1),
                adesso.plusDays(6),
                2.0));
      }
    };
  }

  /** Solo dev e solo con password da ambiente: utente demo (USER) e admin (ADMIN). */
  @Bean
  @Profile("dev")
  CommandLineRunner seedUtentiDemo(
      UtenteRepository utenteRepository,
      PasswordEncoder passwordEncoder,
      @Value("${DEMO_PASSWORD:}") String demoPassword,
      @Value("${ADMIN_PASSWORD:}") String adminPassword) {
    return args -> {
      creaSeManca(
          utenteRepository,
          passwordEncoder,
          "demo",
          "demo@ecocompanion.local",
          "Demo",
          "Utente",
          "DMOUTN90A01H501X",
          demoPassword,
          Ruolo.USER);
      creaSeManca(
          utenteRepository,
          passwordEncoder,
          "admin",
          "admin@ecocompanion.local",
          "Admin",
          "EcoCompanion",
          "DMNADM90A01H501Y",
          adminPassword,
          Ruolo.ADMIN);
    };
  }

  private void creaSeManca(
      UtenteRepository utenteRepository,
      PasswordEncoder passwordEncoder,
      String username,
      String email,
      String nome,
      String cognome,
      String codiceFiscale,
      String password,
      Ruolo ruolo) {
    if (password == null || password.isBlank()) {
      return;
    }
    if (utenteRepository.findByUsername(username).isPresent()) {
      return;
    }
    Utente utente =
        new Utente(
            nome,
            cognome,
            LocalDate.of(1990, 1, 1),
            "Altro",
            codiceFiscale,
            email,
            username,
            passwordEncoder.encode(password));
    utente.setRuolo(ruolo);
    utente.setEmailVerificata(true);
    utente.setCodiceInvito("ECO-" + username.toUpperCase());
    utenteRepository.save(utente);
    log.info("Utente seed dev creato: {} ({})", username, ruolo);
  }
}
