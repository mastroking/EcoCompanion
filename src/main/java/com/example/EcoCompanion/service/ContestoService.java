package com.example.EcoCompanion.service;

import com.example.EcoCompanion.DTO.ContestoDTO.ImprontaDTO;
import com.example.EcoCompanion.DTO.ContestoDTO.ImprontaRequestDTO;
import com.example.EcoCompanion.DTO.ContestoDTO.MeteoAriaDTO;
import com.example.EcoCompanion.DTO.GamificationDTO.AzioneVerdeDTO;
import com.example.EcoCompanion.DTO.GamificationDTO.CondivisioneDTO;
import com.example.EcoCompanion.config.EcoProperties;
import com.example.EcoCompanion.model.Utente;
import com.example.EcoCompanion.repository.UtenteRepository;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Contesto locale e strumenti: meteo/qualita' aria da Open-Meteo (29), calcolatore impronta (30),
 * mappa azioni verdi seed (89) e testo di condivisione social (85).
 */
@Service
public class ContestoService {

  private static final Logger log = LoggerFactory.getLogger(ContestoService.class);

  // Fattori di emissione usati dal calcolatore (kg CO2 per unita'), valori medi di riferimento:
  // auto a benzina/diesel media, volo passeggero, mix elettrico italiano, rifiuti in discarica.
  static final double FATTORE_AUTO_KG_PER_KM = 0.192;
  static final double FATTORE_VOLO_KG_PER_KM = 0.255;
  static final double FATTORE_ELETTRICITA_KG_PER_KWH = 0.256;
  static final double FATTORE_RIFIUTI_KG_PER_KG = 0.45;

  private static final List<AzioneVerdeDTO> AZIONI_VERDI =
      List.of(
          new AzioneVerdeDTO(
              1L, "Isola ecologica comunale", "RICICLO",
              "Conferimento rifiuti speciali e ingombranti", 41.9028, 12.4964),
          new AzioneVerdeDTO(
              2L, "Punto di ricarica bici elettriche", "MOBILITA",
              "Ricarica gratuita per biciclette elettriche", 41.8902, 12.4922),
          new AzioneVerdeDTO(
              3L, "Mercato contadino a km zero", "ALIMENTAZIONE",
              "Prodotti locali ogni sabato mattina", 41.9130, 12.4660),
          new AzioneVerdeDTO(
              4L, "Fontanella pubblica", "ACQUA",
              "Acqua potabile gratuita, porta la borraccia", 41.8986, 12.4769),
          new AzioneVerdeDTO(
              5L, "Stazione bike sharing", "MOBILITA",
              "Biciclette condivise per spostamenti brevi", 45.4642, 9.1900),
          new AzioneVerdeDTO(
              6L, "Centro di riuso e riparazione", "RIUSO",
              "Ripara invece di buttare: elettrodomestici e mobili", 45.4781, 9.2270),
          new AzioneVerdeDTO(
              7L, "Orto urbano condiviso", "VERDE",
              "Coltiva verdura di stagione con il quartiere", 45.4920, 9.1550),
          new AzioneVerdeDTO(
              8L, "Punto raccolta olio esausto", "RICICLO",
              "Non versare l'olio nel lavandino: portalo qui", 40.8518, 14.2681));

  private final EcoProperties properties;
  private final UtenteRepository utenteRepository;
  private final RestClient restClient;

  public ContestoService(EcoProperties properties, UtenteRepository utenteRepository) {
    this.properties = properties;
    this.utenteRepository = utenteRepository;
    SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
    factory.setConnectTimeout(Duration.ofSeconds(3));
    factory.setReadTimeout(Duration.ofSeconds(5));
    this.restClient = RestClient.builder().requestFactory(factory).build();
  }

  /** Meteo e qualita' aria correnti; fallback pulito se Open-Meteo non risponde. */
  @SuppressWarnings("unchecked")
  public MeteoAriaDTO meteoAria(double latitudine, double longitudine) {
    try {
      Map<String, Object> meteo =
          restClient
              .get()
              .uri(
                  properties.getWeather().getBaseUrl()
                      + "/forecast?latitude={lat}&longitude={lon}"
                      + "&current=temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m",
                  latitudine,
                  longitudine)
              .retrieve()
              .body(Map.class);
      Map<String, Object> aria = null;
      try {
        aria =
            restClient
                .get()
                .uri(
                    properties.getWeather().getAirQualityBaseUrl()
                        + "/air-quality?latitude={lat}&longitude={lon}"
                        + "&current=european_aqi,pm2_5,pm10",
                    latitudine,
                    longitudine)
                .retrieve()
                .body(Map.class);
      } catch (RestClientException e) {
        log.warn("Qualita' aria non disponibile: {}", e.getMessage());
      }
      Map<String, Object> corrente = corrente(meteo);
      Map<String, Object> correnteAria = corrente(aria);
      return new MeteoAriaDTO(
          true,
          latitudine,
          longitudine,
          numero(corrente, "temperature_2m"),
          intero(corrente, "relative_humidity_2m"),
          numero(corrente, "wind_speed_10m"),
          intero(corrente, "weather_code"),
          numero(correnteAria, "european_aqi"),
          numero(correnteAria, "pm2_5"),
          numero(correnteAria, "pm10"),
          "Open-Meteo");
    } catch (RestClientException e) {
      log.warn("Meteo non disponibile (offline?): {}", e.getMessage());
      return new MeteoAriaDTO(
          false, latitudine, longitudine, null, null, null, null, null, null, null, "Open-Meteo");
    }
  }

  @SuppressWarnings("unchecked")
  private Map<String, Object> corrente(Map<String, Object> risposta) {
    if (risposta == null) {
      return Map.of();
    }
    Object current = risposta.get("current");
    return current instanceof Map ? (Map<String, Object>) current : Map.of();
  }

  private Double numero(Map<String, Object> mappa, String chiave) {
    Object valore = mappa.get(chiave);
    return valore instanceof Number numero ? numero.doubleValue() : null;
  }

  private Integer intero(Map<String, Object> mappa, String chiave) {
    Object valore = mappa.get(chiave);
    return valore instanceof Number numero ? numero.intValue() : null;
  }

  /** Stima kg CO2 da km, kWh e rifiuti con fattori documentati (voce 30). */
  public ImprontaDTO calcolatoreImpronta(ImprontaRequestDTO richiesta) {
    double kmAuto = valore(richiesta.kmAuto());
    double kmVolo = valore(richiesta.kmVolo());
    double kwh = valore(richiesta.kwh());
    double kgRifiuti = valore(richiesta.kgRifiuti());

    Map<String, Double> dettaglio = new LinkedHashMap<>();
    dettaglio.put("auto", arrotonda(kmAuto * FATTORE_AUTO_KG_PER_KM));
    dettaglio.put("volo", arrotonda(kmVolo * FATTORE_VOLO_KG_PER_KM));
    dettaglio.put("elettricita", arrotonda(kwh * FATTORE_ELETTRICITA_KG_PER_KWH));
    dettaglio.put("rifiuti", arrotonda(kgRifiuti * FATTORE_RIFIUTI_KG_PER_KG));
    double totale = dettaglio.values().stream().mapToDouble(Double::doubleValue).sum();

    Map<String, Double> fattori = new LinkedHashMap<>();
    fattori.put("kgCo2PerKmAuto", FATTORE_AUTO_KG_PER_KM);
    fattori.put("kgCo2PerKmVolo", FATTORE_VOLO_KG_PER_KM);
    fattori.put("kgCo2PerKwh", FATTORE_ELETTRICITA_KG_PER_KWH);
    fattori.put("kgCo2PerKgRifiuti", FATTORE_RIFIUTI_KG_PER_KG);

    String voceMaggiore =
        dettaglio.entrySet().stream()
            .max(Map.Entry.comparingByValue())
            .map(Map.Entry::getKey)
            .orElse("auto");
    String suggerimento =
        switch (voceMaggiore) {
          case "volo" -> "Il volo pesa di piu': valuta il treno per le tratte brevi.";
          case "elettricita" ->
              "L'elettricita' pesa di piu': LED, elettrodomestici efficienti e spegni gli standby.";
          case "rifiuti" ->
              "I rifiuti pesano di piu': differenzia, compostaggio e meno imballaggi.";
          default ->
              "L'auto pesa di piu': bici, mezzi pubblici o carpooling per i tragitti brevi.";
        };
    return new ImprontaDTO(arrotonda(totale), dettaglio, fattori, suggerimento);
  }

  private double valore(Double numero) {
    return numero == null ? 0 : numero;
  }

  private double arrotonda(double valore) {
    return Math.round(valore * 100.0) / 100.0;
  }

  public List<AzioneVerdeDTO> azioniVerdi() {
    return AZIONI_VERDI;
  }

  /** Testo e link di condivisione del risultato (voce 85). */
  public CondivisioneDTO condivisione(String username) {
    Utente utente =
        utenteRepository
            .findByUsername(username)
            .orElseThrow(
                () -> com.example.EcoCompanion.exception.ApiException.nonTrovato("Utente non trovato"));
    String link = properties.getMail().getBaseUrl();
    String testo =
        "Con EcoCompanion ho guadagnato "
            + utente.getPuntiTotaliGuadagnati()
            + " punti ecologici e sono livello "
            + utente.livelloNome()
            + "! Riduci anche tu la tua impronta: "
            + link;
    String codificato = URLEncoder.encode(testo, StandardCharsets.UTF_8);
    String linkCodificato = URLEncoder.encode(link, StandardCharsets.UTF_8);
    return new CondivisioneDTO(
        testo,
        link,
        "https://wa.me/?text=" + codificato,
        "https://t.me/share/url?url=" + linkCodificato + "&text=" + codificato,
        "https://twitter.com/intent/tweet?text=" + codificato);
  }
}
