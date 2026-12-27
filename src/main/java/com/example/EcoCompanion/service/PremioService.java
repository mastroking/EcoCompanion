package com.example.EcoCompanion.service;

import com.example.EcoCompanion.entity.Premio;
import com.example.EcoCompanion.entity.Riscatto;
import com.example.EcoCompanion.model.Utente;
import com.example.EcoCompanion.repository.PremioRepository;
import com.example.EcoCompanion.repository.RiscattoRepository;
import com.example.EcoCompanion.repository.UtenteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PremioService {

    private final PremioRepository premioRepository;
    private final RiscattoRepository riscattoRepository;
    private final UtenteRepository utenteRepository;

    public PremioService(PremioRepository premioRepository,
                         RiscattoRepository riscattoRepository,
                         UtenteRepository utenteRepository) {
        this.premioRepository = premioRepository;
        this.riscattoRepository = riscattoRepository;
        this.utenteRepository = utenteRepository;
    }

    public List<Premio> catalogo() {
        return premioRepository.findByAttivoTrueAndDisponibilitaGreaterThan(0);
    }

    @Transactional
    public Riscatto riscatta(String username, Long premioId) {
        Utente utente = utenteRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Utente non trovato"));
        Premio premio = premioRepository.findById(premioId)
                .orElseThrow(() -> new IllegalArgumentException("Premio non trovato"));
        if (!Boolean.TRUE.equals(premio.getAttivo()) || premio.getDisponibilita() <= 0) {
            throw new IllegalArgumentException("Premio non disponibile");
        }
        int punti = utente.getPuntiEcologici() == null ? 0 : utente.getPuntiEcologici();
        if (punti < premio.getCostoPunti()) {
            throw new IllegalArgumentException("Punti insufficienti");
        }
        utente.setPuntiEcologici(punti - premio.getCostoPunti());
        premio.setDisponibilita(premio.getDisponibilita() - 1);
        utenteRepository.save(utente);
        premioRepository.save(premio);
        return riscattoRepository.save(new Riscatto(utente, premio, premio.getCostoPunti()));
    }

    public List<Riscatto> mieiRiscatti(String username) {
        return riscattoRepository.findByUtenteUsernameOrderByTimestampDesc(username);
    }
}
