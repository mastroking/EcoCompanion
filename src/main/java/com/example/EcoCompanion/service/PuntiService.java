package com.example.EcoCompanion.service;

import com.example.EcoCompanion.config.EcoProperties;
import com.example.EcoCompanion.entity.PollutionData;
import java.math.BigInteger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Regole dei punti ecologici (voce 21, configurabili in eco.punti): quando un rilevamento migliora
 * rispetto al precedente, punti in proporzione alla riduzione di CO2, energia e rifiuti. Default:
 * 1 punto ogni 1% di riduzione, fino a 100 punti per voce. Il costruttore senza argomenti resta
 * per i test esistenti e usa i default.
 */
@Service
public class PuntiService {

  private final EcoProperties properties;

  public PuntiService() {
    this(new EcoProperties());
  }

  @Autowired
  public PuntiService(EcoProperties properties) {
    this.properties = properties;
  }

  public int calcolaPunti(PollutionData precedente, PollutionData nuovo) {
    return calcolaPunti(precedente, nuovo, properties.getPunti().getEventoMoltiplicatore());
  }

  /** Come sopra, con moltiplicatore evento (voce 88: es. punti doppi). */
  public int calcolaPunti(PollutionData precedente, PollutionData nuovo, double moltiplicatore) {
    if (precedente == null || nuovo == null) {
      return 0;
    }
    int punti = 0;
    punti += puntiPerRiduzione(precedente.getCo2Emissions(), nuovo.getCo2Emissions());
    punti += puntiPerRiduzione(precedente.getEnergyConsumption(), nuovo.getEnergyConsumption());
    punti += puntiPerRiduzione(precedente.getWasteProduced(), nuovo.getWasteProduced());
    double fattore = moltiplicatore <= 0 ? 1.0 : moltiplicatore;
    return (int) Math.round(punti * fattore);
  }

  private int puntiPerRiduzione(BigInteger prima, BigInteger dopo) {
    if (prima == null || dopo == null || prima.signum() <= 0) {
      return 0;
    }
    BigInteger riduzione = prima.subtract(dopo);
    if (riduzione.signum() <= 0) {
      return 0;
    }
    int percentuale = riduzione.multiply(BigInteger.valueOf(100)).divide(prima).intValue();
    int punti = percentuale * properties.getPunti().getPerPercentuale();
    return Math.min(punti, properties.getPunti().getMaxPerVoce());
  }
}
