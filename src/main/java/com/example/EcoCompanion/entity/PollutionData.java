package com.example.EcoCompanion.entity;

import com.example.EcoCompanion.model.Utente;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigInteger;
import java.time.LocalDateTime;

/** Singolo rilevamento di inquinamento inserito dall'utente (CO2 kg, energia kWh, rifiuti kg). */
@Entity
@Table(name = "pollution_data")
public class PollutionData {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id", nullable = false)
  private Utente utente;

  @Column(nullable = false)
  private LocalDateTime timestamp;

  @Column(name = "co2_emissions")
  private BigInteger co2Emissions;

  @Column(name = "energy_consumption")
  private BigInteger energyConsumption;

  @Column(name = "waste_produced")
  private BigInteger wasteProduced;

  public PollutionData() {}

  public PollutionData(
      Long id,
      Utente utente,
      LocalDateTime timestamp,
      BigInteger co2Emissions,
      BigInteger energyConsumption,
      BigInteger wasteProduced) {
    this.id = id;
    this.utente = utente;
    this.timestamp = timestamp;
    this.co2Emissions = co2Emissions;
    this.energyConsumption = energyConsumption;
    this.wasteProduced = wasteProduced;
  }

  public PollutionData(
      Utente utente,
      LocalDateTime timestamp,
      BigInteger co2Emissions,
      BigInteger energyConsumption,
      BigInteger wasteProduced) {
    this.utente = utente;
    this.timestamp = timestamp;
    this.co2Emissions = co2Emissions;
    this.energyConsumption = energyConsumption;
    this.wasteProduced = wasteProduced;
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public Utente getUtente() {
    return utente;
  }

  public void setUtente(Utente utente) {
    this.utente = utente;
  }

  public LocalDateTime getTimestamp() {
    return timestamp;
  }

  public void setTimestamp(LocalDateTime timestamp) {
    this.timestamp = timestamp;
  }

  public BigInteger getCo2Emissions() {
    return co2Emissions;
  }

  public void setCo2Emissions(BigInteger co2Emissions) {
    this.co2Emissions = co2Emissions;
  }

  public BigInteger getEnergyConsumption() {
    return energyConsumption;
  }

  public void setEnergyConsumption(BigInteger energyConsumption) {
    this.energyConsumption = energyConsumption;
  }

  public BigInteger getWasteProduced() {
    return wasteProduced;
  }

  public void setWasteProduced(BigInteger wasteProduced) {
    this.wasteProduced = wasteProduced;
  }

  @Override
  public String toString() {
    return "PollutionData{id="
        + id
        + ", utenteId="
        + (utente != null ? utente.getId() : "null")
        + ", timestamp="
        + timestamp
        + ", co2Emissions="
        + co2Emissions
        + ", energyConsumption="
        + energyConsumption
        + ", wasteProduced="
        + wasteProduced
        + '}';
  }
}
