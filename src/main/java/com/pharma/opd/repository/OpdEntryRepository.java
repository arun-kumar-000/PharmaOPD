package com.pharma.opd.repository;

import com.pharma.opd.model.OpdEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OpdEntryRepository extends JpaRepository<OpdEntry, Long> {
    List<OpdEntry> findByStatusNotOrderByVisitDateDesc(String status);

    List<OpdEntry> findAllByOrderByVisitDateDesc();
}
