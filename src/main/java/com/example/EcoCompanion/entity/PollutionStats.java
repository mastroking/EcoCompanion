package com.example.EcoCompanion.entity;

import com.example.EcoCompanion.model.Utente;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigInteger;

/** Statistiche aggregate dei rilevamenti di un utente: totali e medie per voce. */
@Entity
@Table(name = "pollution_stats")
public class PollutionStats {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne
  @JoinColumn(name = "user_id")
  private Utente utente;

  @Column(name = "total_co2")
  private BigInteger totalCO2;

  @Column(name = "total_energy")
  private BigInteger totalEnergy;

  @Column(name = "total_waste")
  private BigInteger totalWaste;

  @Column(name = "average_co2")
  private BigInteger averageCO2;

  @Column(name = "average_energy")
  private BigInteger averageEnergy;

  @Column(name = "average_waste")
  private BigInteger averageWaste;

  public PollutionStats() {}

  public PollutionStats(
      Utente utente, BigInteger totalCO2, BigInteger totalEnergy, BigInteger totalWaste) {
    this.utente = utente;
    this.totalCO2 = totalCO2;
    this.totalEnergy = totalEnergy;
    this.totalWaste = totalWaste;
    // Medie su base mensile (30 giorni), come nella versione originale.
    this.averageCO2 = totalCO2 == null ? null : totalCO2.divide(BigInteger.valueOf(30));
    this.averageEnergy = totalEnergy == null ? null : totalEnergy.divide(BigInteger.valueOf(30));
    this.averageWaste = totalWaste == null ? null : totalWaste.divide(BigInteger.valueOf(30));
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public Utente getUser() {
    return utente;
  }

  public void setUser(Utente utente) {
    this.utente = utente;
  }

  public Utente getUtente() {
    return utente;
  }

  public void setUtente(Utente utente) {
    this.utente = utente;
  }

  public BigInteger getTotalCO2() {
    return totalCO2;
  }

  public void setTotalCO2(BigInteger totalCO2) {
    this.totalCO2 = totalCO2;
  }

  public BigInteger getTotalEnergy() {
    return totalEnergy;
  }

  public void setTotalEnergy(BigInteger totalEnergy) {
    this.totalEnergy = totalEnergy;
  }

  public BigInteger getTotalWaste() {
    return totalWaste;
  }

  public void setTotalWaste(BigInteger totalWaste) {
    this.totalWaste = totalWaste;
  }

  public BigInteger getAverageCO2() {
    return averageCO2;
  }

  public void setAverageCO2(BigInteger averageCO2) {
    this.averageCO2 = averageCO2;
  }

  /** Alias con la grafia usata dai servizi: prima era un no-op, ora imposta davvero la media. */
  public void setAverageCo2(BigInteger averageCo2) {
    this.averageCO2 = averageCo2;
  }

  public BigInteger getAverageEnergy() {
    return averageEnergy;
  }

  public void setAverageEnergy(BigInteger averageEnergy) {
    this.averageEnergy = averageEnergy;
  }

  public BigInteger getAverageWaste() {
    return averageWaste;
  }

  public void setAverageWaste(BigInteger averageWaste) {
    this.averageWaste = averageWaste;
  }
}
