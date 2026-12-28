package com.example.EcoCompanion.repository;

import com.example.EcoCompanion.entity.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

  Page<AuditLog> findAllByOrderByTimestampDesc(Pageable pageable);

  Page<AuditLog> findByUsernameOrderByTimestampDesc(String username, Pageable pageable);
}
