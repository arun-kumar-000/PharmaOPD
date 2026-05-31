package com.pharma.opd.repository;

import com.pharma.opd.model.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Pageable;
import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    List<AuditLog> findByUsernameOrderByTimestampDesc(String username);

    List<AuditLog> findAllByOrderByTimestampDesc(Pageable pageable);
}
