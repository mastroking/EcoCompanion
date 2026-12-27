package com.example.EcoCompanion.entity;

import com.example.EcoCompanion.model.Utente;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "riscatto")
public class Riscatto {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "user_id", nullable = false)
    private Utente utente;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "premio_id", nullable = false)
    private Premio premio;
    @Column(name = "punti_spesi", nullable = false)
    private Integer puntiSpesi;
    @Column(nullable = false)
    private LocalDateTime timestamp = LocalDateTime.now();
    @Column(nullable = false)
    private String stato = "IN_ATTESA";

    public Riscatto() {}
    public Riscatto(Utente utente, Premio premio, Integer puntiSpesi) {
        this.utente = utente; this.premio = premio; this.puntiSpesi = puntiSpesi;
    }
    public Long getId() { return id; }
    public Utente getUtente() { return utente; }
    public Premio getPremio() { return premio; }
    public Integer getPuntiSpesi() { return puntiSpesi; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public String getStato() { return stato; }
    public void setStato(String stato) { this.stato = stato; }
}
