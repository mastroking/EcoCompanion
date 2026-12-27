package com.example.EcoCompanion.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "premio")
public class Premio {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String nome;
    private String descrizione;
    @Column(name = "costo_punti", nullable = false)
    private Integer costoPunti;
    @Column(nullable = false)
    private Integer disponibilita = 0;
    @Column(nullable = false)
    private Boolean attivo = true;

    public Premio() {}
    public Premio(String nome, String descrizione, Integer costoPunti, Integer disponibilita) {
        this.nome = nome; this.descrizione = descrizione;
        this.costoPunti = costoPunti; this.disponibilita = disponibilita;
    }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getDescrizione() { return descrizione; }
    public void setDescrizione(String descrizione) { this.descrizione = descrizione; }
    public Integer getCostoPunti() { return costoPunti; }
    public void setCostoPunti(Integer costoPunti) { this.costoPunti = costoPunti; }
    public Integer getDisponibilita() { return disponibilita; }
    public void setDisponibilita(Integer disponibilita) { this.disponibilita = disponibilita; }
    public Boolean getAttivo() { return attivo; }
    public void setAttivo(Boolean attivo) { this.attivo = attivo; }
}
