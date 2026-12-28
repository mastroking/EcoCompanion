package com.example.EcoCompanion.DTO;

import com.example.EcoCompanion.entity.AuditLog;
import com.example.EcoCompanion.entity.Riscatto;
import java.time.LocalDateTime;

/** DTO dell'area amministrazione (voci 17, 20). */
public final class AdminDTO {

  private AdminDTO() {}

  public record AuditDTO(
      Long id, String username, String azione, String dettaglio, LocalDateTime timestamp) {

    public static AuditDTO da(AuditLog log) {
      return new AuditDTO(
          log.getId(), log.getUsername(), log.getAzione(), log.getDettaglio(), log.getTimestamp());
    }
  }

  public record RiscattoAdminDTO(
      Long riscattoId,
      String username,
      String premio,
      Integer puntiSpesi,
      String stato,
      String codice,
      LocalDateTime timestamp,
      LocalDateTime scadenzaRitiro) {

    public static RiscattoAdminDTO da(Riscatto riscatto) {
      return new RiscattoAdminDTO(
          riscatto.getId(),
          riscatto.getUtente() == null ? null : riscatto.getUtente().getUsername(),
          riscatto.getPremio() == null ? null : riscatto.getPremio().getNome(),
          riscatto.getPuntiSpesi(),
          riscatto.getStato(),
          riscatto.getCodice(),
          riscatto.getTimestamp(),
          riscatto.getScadenzaRitiro());
    }
  }
}
