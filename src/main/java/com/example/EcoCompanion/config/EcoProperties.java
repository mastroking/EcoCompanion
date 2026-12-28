package com.example.EcoCompanion.config;

import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Regole configurabili di EcoCompanion (prefisso {@code eco} in application.yml): punti, premi,
 * sicurezza, CORS, email, meteo, inviti e quiz. I default qui sotto valgono se la chiave manca.
 */
@ConfigurationProperties(prefix = "eco")
public class EcoProperties {

  private Punti punti = new Punti();
  private Premi premi = new Premi();
  private Sicurezza sicurezza = new Sicurezza();
  private Cors cors = new Cors();
  private Mail mail = new Mail();
  private Weather weather = new Weather();
  private Inviti inviti = new Inviti();
  private Quiz quiz = new Quiz();

  public Punti getPunti() {
    return punti;
  }

  public void setPunti(Punti punti) {
    this.punti = punti;
  }

  public Premi getPremi() {
    return premi;
  }

  public void setPremi(Premi premi) {
    this.premi = premi;
  }

  public Sicurezza getSicurezza() {
    return sicurezza;
  }

  public void setSicurezza(Sicurezza sicurezza) {
    this.sicurezza = sicurezza;
  }

  public Cors getCors() {
    return cors;
  }

  public void setCors(Cors cors) {
    this.cors = cors;
  }

  public Mail getMail() {
    return mail;
  }

  public void setMail(Mail mail) {
    this.mail = mail;
  }

  public Weather getWeather() {
    return weather;
  }

  public void setWeather(Weather weather) {
    this.weather = weather;
  }

  public Inviti getInviti() {
    return inviti;
  }

  public void setInviti(Inviti inviti) {
    this.inviti = inviti;
  }

  public Quiz getQuiz() {
    return quiz;
  }

  public void setQuiz(Quiz quiz) {
    this.quiz = quiz;
  }

  public static class Punti {
    /** Punti per ogni 1% di riduzione, per singola voce (CO2, energia, rifiuti). */
    private int perPercentuale = 1;

    private int maxPerVoce = 100;
    private int tettoGiornaliero = 300;
    private int streakBonus = 10;
    private int streakGiorniSoglia = 3;
    /** Moltiplicatore base; un evento attivo puo' alzarlo (voce 88). */
    private double eventoMoltiplicatore = 1.0;

    private int obiettivoSettimanale = 100;
    private int obiettivoMensile = 400;

    public int getPerPercentuale() {
      return perPercentuale;
    }

    public void setPerPercentuale(int perPercentuale) {
      this.perPercentuale = perPercentuale;
    }

    public int getMaxPerVoce() {
      return maxPerVoce;
    }

    public void setMaxPerVoce(int maxPerVoce) {
      this.maxPerVoce = maxPerVoce;
    }

    public int getTettoGiornaliero() {
      return tettoGiornaliero;
    }

    public void setTettoGiornaliero(int tettoGiornaliero) {
      this.tettoGiornaliero = tettoGiornaliero;
    }

    public int getStreakBonus() {
      return streakBonus;
    }

    public void setStreakBonus(int streakBonus) {
      this.streakBonus = streakBonus;
    }

    public int getStreakGiorniSoglia() {
      return streakGiorniSoglia;
    }

    public void setStreakGiorniSoglia(int streakGiorniSoglia) {
      this.streakGiorniSoglia = streakGiorniSoglia;
    }

    public double getEventoMoltiplicatore() {
      return eventoMoltiplicatore;
    }

    public void setEventoMoltiplicatore(double eventoMoltiplicatore) {
      this.eventoMoltiplicatore = eventoMoltiplicatore;
    }

    public int getObiettivoSettimanale() {
      return obiettivoSettimanale;
    }

    public void setObiettivoSettimanale(int obiettivoSettimanale) {
      this.obiettivoSettimanale = obiettivoSettimanale;
    }

    public int getObiettivoMensile() {
      return obiettivoMensile;
    }

    public void setObiettivoMensile(int obiettivoMensile) {
      this.obiettivoMensile = obiettivoMensile;
    }
  }

  public static class Premi {
    private int scadenzaPuntiMesi = 12;
    private int giorniScadenzaRitiro = 30;

    public int getScadenzaPuntiMesi() {
      return scadenzaPuntiMesi;
    }

    public void setScadenzaPuntiMesi(int scadenzaPuntiMesi) {
      this.scadenzaPuntiMesi = scadenzaPuntiMesi;
    }

    public int getGiorniScadenzaRitiro() {
      return giorniScadenzaRitiro;
    }

    public void setGiorniScadenzaRitiro(int giorniScadenzaRitiro) {
      this.giorniScadenzaRitiro = giorniScadenzaRitiro;
    }
  }

  public static class Sicurezza {
    private int maxTentativi = 5;
    private int bloccoMinuti = 15;
    private int rateLimitRichieste = 20;
    private int rateLimitFinestraSecondi = 60;
    private int accessTokenMinuti = 15;
    private int refreshTokenGiorni = 30;

    public int getMaxTentativi() {
      return maxTentativi;
    }

    public void setMaxTentativi(int maxTentativi) {
      this.maxTentativi = maxTentativi;
    }

    public int getBloccoMinuti() {
      return bloccoMinuti;
    }

    public void setBloccoMinuti(int bloccoMinuti) {
      this.bloccoMinuti = bloccoMinuti;
    }

    public int getRateLimitRichieste() {
      return rateLimitRichieste;
    }

    public void setRateLimitRichieste(int rateLimitRichieste) {
      this.rateLimitRichieste = rateLimitRichieste;
    }

    public int getRateLimitFinestraSecondi() {
      return rateLimitFinestraSecondi;
    }

    public void setRateLimitFinestraSecondi(int rateLimitFinestraSecondi) {
      this.rateLimitFinestraSecondi = rateLimitFinestraSecondi;
    }

    public int getAccessTokenMinuti() {
      return accessTokenMinuti;
    }

    public void setAccessTokenMinuti(int accessTokenMinuti) {
      this.accessTokenMinuti = accessTokenMinuti;
    }

    public int getRefreshTokenGiorni() {
      return refreshTokenGiorni;
    }

    public void setRefreshTokenGiorni(int refreshTokenGiorni) {
      this.refreshTokenGiorni = refreshTokenGiorni;
    }
  }

  public static class Cors {
    private List<String> origins = new ArrayList<>(List.of("http://localhost:8080"));

    public List<String> getOrigins() {
      return origins;
    }

    public void setOrigins(List<String> origins) {
      this.origins = origins;
    }
  }

  public static class Mail {
    private boolean enabled = false;
    private String from = "no-reply@ecocompanion.local";
    private String baseUrl = "http://localhost:8080";

    public boolean isEnabled() {
      return enabled;
    }

    public void setEnabled(boolean enabled) {
      this.enabled = enabled;
    }

    public String getFrom() {
      return from;
    }

    public void setFrom(String from) {
      this.from = from;
    }

    public String getBaseUrl() {
      return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
      this.baseUrl = baseUrl;
    }
  }

  public static class Weather {
    private String baseUrl = "https://api.open-meteo.com/v1";
    private String airQualityBaseUrl = "https://air-quality-api.open-meteo.com/v1";

    public String getBaseUrl() {
      return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
      this.baseUrl = baseUrl;
    }

    public String getAirQualityBaseUrl() {
      return airQualityBaseUrl;
    }

    public void setAirQualityBaseUrl(String airQualityBaseUrl) {
      this.airQualityBaseUrl = airQualityBaseUrl;
    }
  }

  public static class Inviti {
    private int puntiInvito = 50;

    public int getPuntiInvito() {
      return puntiInvito;
    }

    public void setPuntiInvito(int puntiInvito) {
      this.puntiInvito = puntiInvito;
    }
  }

  public static class Quiz {
    private int puntiRispostaCorretta = 10;

    public int getPuntiRispostaCorretta() {
      return puntiRispostaCorretta;
    }

    public void setPuntiRispostaCorretta(int puntiRispostaCorretta) {
      this.puntiRispostaCorretta = puntiRispostaCorretta;
    }
  }
}
