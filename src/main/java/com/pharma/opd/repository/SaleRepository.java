package com.pharma.opd.repository;

import com.pharma.opd.model.Sale;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDateTime;
import java.util.List;

public interface SaleRepository extends JpaRepository<Sale, Long> {
    List<Sale> findByDeletedFalse();

    List<Sale> findByDeletedFalseOrderBySaleDateDesc();

    @Query("SELECT COALESCE(SUM(s.netAmount), 0) FROM Sale s WHERE s.deleted = false AND s.saleDate >= :startDate AND s.saleDate <= :endDate")
    Double sumPaidSales(LocalDateTime startDate, LocalDateTime endDate);

    List<Sale> findBySaleDateBetweenAndDeletedFalse(LocalDateTime start, LocalDateTime end);

    @Query("SELECT s FROM Sale s WHERE s.deleted = false AND (s.patientName LIKE %:q% OR s.invoiceNumber LIKE %:q%)")
    List<Sale> search(String q);
}
