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
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;

/** Badge ottenuto da un utente. */
@Entity
@Table(
    name = "utente_badge",
    uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "badge_id"}))
public class UtenteBadge {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id", nullable = false)
  private Utente utente;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "badge_id", nullable = false)
  private Badge badge;

  @Column(name = "ottenuto_il", nullable = false)
  private LocalDateTime ottenutoIl = LocalDateTime.now();

  public UtenteBadge() {}

  public UtenteBadge(Utente utente, Badge badge) {
    this.utente = utente;
    this.badge = badge;
  }

  public Long getId() {
    return id;
  }

  public Utente getUtente() {
    return utente;
  }

  public void setUtente(Utente utente) {
    this.utente = utente;
  }

  public Badge getBadge() {
    return badge;
  }

  public void setBadge(Badge badge) {
    this.badge = badge;
  }

  public LocalDateTime getOttenutoIl() {
    return ottenutoIl;
  }

  public void setOttenutoIl(LocalDateTime ottenutoIl) {
    this.ottenutoIl = ottenutoIl;
  }
}
