package com.example.EcoCompanion.service;

import com.example.EcoCompanion.DTO.GamificationDTO.QuizDomandaDTO;
import com.example.EcoCompanion.DTO.GamificationDTO.QuizEsitoDTO;
import com.example.EcoCompanion.config.EcoProperties;
import com.example.EcoCompanion.entity.MovimentoPunti;
import com.example.EcoCompanion.entity.QuizRisposta;
import com.example.EcoCompanion.exception.ApiException;
import com.example.EcoCompanion.exception.ErrorCode;
import com.example.EcoCompanion.model.Utente;
import com.example.EcoCompanion.repository.QuizRispostaRepository;
import com.example.EcoCompanion.repository.UtenteRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Quiz educativo giornaliero (voce 87): domande seed nel codice, una risposta al giorno, punti se
 * corretta. La domanda ruota in base al giorno dell'anno.
 */
@Service
public class QuizService {

  private record Domanda(
      long id, String testo, List<String> opzioni, int indiceCorretto, String spiegazione) {}

  private static final List<Domanda> DOMANDE =
      List.of(
          new Domanda(
              1,
              "Quale di queste azioni riduce di piu' le emissioni di CO2 in un anno?",
              List.of(
                  "Usare borse riutilizzabili",
                  "Andare al lavoro in bici invece che in auto",
                  "Spegnere la luce uscendo da una stanza",
                  "Usare una borraccia"),
              1,
              "Spostarsi in bici elimina le emissioni del tragitto quotidiano, la voce piu' "
                  + "pesante per molte persone."),
          new Domanda(
              2,
              "Quanta CO2 assorbe circa un albero adulto in un anno?",
              List.of("Circa 2 kg", "Circa 21 kg", "Circa 200 kg", "Circa 2 tonnellate"),
              1,
              "Un albero adulto assorbe in media circa 21 kg di CO2 all'anno."),
          new Domanda(
              3,
              "Quale materiale si ricicla all'infinito senza perdere qualita'?",
              List.of("Plastica", "Carta", "Vetro", "Tessuti misti"),
              2,
              "Il vetro puo' essere rifuso infinite volte senza degradarsi."),
          new Domanda(
              4,
              "Cosa significa l'etichetta energetica A su un elettrodomestico?",
              List.of(
                  "Costa di piu'",
                  "Consuma meno energia a parita' di prestazioni",
                  "Dura di piu'",
                  "E' prodotta in Europa"),
              1,
              "La classe A indica la massima efficienza energetica nella scala attuale."),
          new Domanda(
              5,
              "Qual e' la principale fonte di emissioni di gas serra a livello mondiale?",
              List.of("Agricoltura", "Trasporti", "Energia da combustibili fossili", "Rifiuti"),
              2,
              "Produzione di energia da carbone, petrolio e gas e' la prima fonte di emissioni."),
          new Domanda(
              6,
              "Quanto tempo impiega una bottiglia di plastica a degradarsi in natura?",
              List.of("Circa 10 anni", "Circa 50 anni", "Circa 450 anni", "Non si degrada mai"),
              2,
              "Una bottiglia PET puo' impiegare circa 450 anni a degradarsi."),
          new Domanda(
              7,
              "Quale gas e' il principale responsabile dell'effetto serra antropico?",
              List.of("Ossigeno", "Anidride carbonica", "Azoto", "Elio"),
              1,
              "La CO2 da combustibili fossili e' il principale gas serra di origine umana."),
          new Domanda(
              8,
              "Ridurre gli sprechi alimentari aiuta il clima soprattutto perche':",
              List.of(
                  "Si compra meno plastica",
                  "Si evitano le emissioni di produzione e smaltimento del cibo buttato",
                  "Si usa meno acqua in cucina",
                  "Si va meno al supermercato"),
              1,
              "Il cibo buttato spreca tutte le emissioni servite a produrlo e trasportarlo."),
          new Domanda(
              9,
              "Una lampadina LED rispetto a una a incandescenza consuma circa:",
              List.of("Lo stesso", "La meta'", "Un decimo", "Il doppio"),
              2,
              "Un LED consuma circa il 10% di una lampadina a incandescenza a parita' di luce."),
          new Domanda(
              10,
              "Quale mezzo emette meno CO2 per passeggero su lunghe distanze?",
              List.of("Aereo", "Auto con una persona", "Treno", "Traghetto"),
              2,
              "Il treno e' in genere il mezzo a piu' basse emissioni per passeggero-chilometro."));

  private final QuizRispostaRepository quizRispostaRepository;
  private final UtenteRepository utenteRepository;
  private final MovimentoPuntiService movimentoPuntiService;
  private final GamificationService gamificationService;
  private final EcoProperties properties;

  public QuizService(
      QuizRispostaRepository quizRispostaRepository,
      UtenteRepository utenteRepository,
      MovimentoPuntiService movimentoPuntiService,
      GamificationService gamificationService,
      EcoProperties properties) {
    this.quizRispostaRepository = quizRispostaRepository;
    this.utenteRepository = utenteRepository;
    this.movimentoPuntiService = movimentoPuntiService;
    this.gamificationService = gamificationService;
    this.properties = properties;
  }

  public QuizDomandaDTO domandaDelGiorno(String username) {
    Domanda domanda = domandaDiOggi();
    boolean giaRisposto =
        quizRispostaRepository.findByUtenteUsernameAndData(username, LocalDate.now()).isPresent();
    return new QuizDomandaDTO(domanda.id(), domanda.testo(), domanda.opzioni(), giaRisposto);
  }

  @Transactional
  public QuizEsitoDTO rispondi(String username, Long domandaId, int indiceRisposta) {
    Domanda domanda =
        DOMANDE.stream()
            .filter(d -> d.id() == domandaId)
            .findFirst()
            .orElseThrow(() -> ApiException.nonTrovato("Domanda non trovata"));
    if (indiceRisposta < 0 || indiceRisposta >= domanda.opzioni().size()) {
      throw ApiException.validazione("Indice risposta non valido");
    }
    LocalDate oggi = LocalDate.now();
    if (quizRispostaRepository.findByUtenteUsernameAndData(username, oggi).isPresent()) {
      throw new ApiException(
          HttpStatus.CONFLICT, ErrorCode.QUIZ_GIA_RISPOSTO, "Hai già risposto al quiz di oggi");
    }
    Utente utente =
        utenteRepository
            .findByUsername(username)
            .orElseThrow(() -> ApiException.nonTrovato("Utente non trovato"));
    boolean corretta = indiceRisposta == domanda.indiceCorretto();
    quizRispostaRepository.save(new QuizRisposta(utente, domanda.id(), corretta, oggi));
    int punti = 0;
    if (corretta) {
      punti = properties.getQuiz().getPuntiRispostaCorretta();
      movimentoPuntiService.accredita(
          utente, punti, MovimentoPunti.TIPO_QUIZ, "Quiz ambientale: risposta corretta");
      gamificationService.verificaBadge(utente);
    }
    return new QuizEsitoDTO(corretta, punti, domanda.indiceCorretto(), domanda.spiegazione());
  }

  private Domanda domandaDiOggi() {
    int indice = LocalDate.now().getDayOfYear() % DOMANDE.size();
    return DOMANDE.get(indice);
  }
}
