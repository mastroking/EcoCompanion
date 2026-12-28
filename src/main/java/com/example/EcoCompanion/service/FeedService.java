package com.example.EcoCompanion.service;

import com.example.EcoCompanion.entity.FeedEvento;
import com.example.EcoCompanion.model.Utente;
import com.example.EcoCompanion.repository.FeedEventoRepository;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Feed attivita' opt-in (voce 84): pubblica solo se l'utente ha dato il consenso. */
@Service
public class FeedService {

  private final FeedEventoRepository feedEventoRepository;

  public FeedService(FeedEventoRepository feedEventoRepository) {
    this.feedEventoRepository = feedEventoRepository;
  }

  @Transactional
  public void pubblica(Utente utente, String tipo, String messaggio) {
    if (utente == null || !utente.isFeedOptIn()) {
      return;
    }
    feedEventoRepository.save(new FeedEvento(utente, tipo, messaggio));
  }

  public List<FeedEvento> ultimi(int quanti) {
    return feedEventoRepository.findByUtenteFeedOptInTrueOrderByTimestampDesc(
        PageRequest.of(0, Math.max(1, Math.min(quanti, 100))));
  }
}
