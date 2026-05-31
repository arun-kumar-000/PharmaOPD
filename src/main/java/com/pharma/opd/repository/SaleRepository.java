package com.pharma.opd.repository;

import com.pharma.opd.model.Sale;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDateTime;
import java.util.List;

public interface SaleRepository extends JpaRepository<Sale, Long> {
    @Query("SELECT COALESCE(SUM(s.totalAmount), 0) FROM Sale s WHERE s.saleDate >= :startDate AND s.saleDate <= :endDate")
    Double sumByDateRange(LocalDateTime startDate, LocalDateTime endDate);

    List<Sale> findBySaleDateBetween(LocalDateTime start, LocalDateTime end);

    List<Sale> findTop10ByOrderBySaleDateDesc();
}
