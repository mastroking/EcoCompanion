package com.example.EcoCompanion.service;

import com.example.EcoCompanion.entity.AuditLog;
import com.example.EcoCompanion.repository.AuditLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/** Audit log (voce 20): login, riscatti, modifiche punti, azioni admin. */
@Service
public class AuditService {

  private static final Logger log = LoggerFactory.getLogger(AuditService.class);

  private final AuditLogRepository auditLogRepository;

  public AuditService(AuditLogRepository auditLogRepository) {
    this.auditLogRepository = auditLogRepository;
  }

  /** REQUIRES_NEW: l'audit resta anche se la transazione chiamante va in rollback. */
  @Transactional(propagation = Propagation.REQUIRES_NEW)
  public void registra(String username, String azione, String dettaglio) {
    try {
      String dettaglioSicuro =
          dettaglio == null ? null : dettaglio.substring(0, Math.min(dettaglio.length(), 1000));
      auditLogRepository.save(new AuditLog(username, azione, dettaglioSicuro));
    } catch (RuntimeException e) {
      // L'audit non deve mai far fallire l'operazione principale.
      log.warn("Audit non salvato per azione {} di {}", azione, username, e);
    }
  }
}
