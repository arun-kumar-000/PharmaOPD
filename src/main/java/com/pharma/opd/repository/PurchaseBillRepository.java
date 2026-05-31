package com.pharma.opd.repository;

import com.pharma.opd.model.PurchaseBill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDate;
import java.util.List;

public interface PurchaseBillRepository extends JpaRepository<PurchaseBill, Long> {
    List<PurchaseBill> findBySupplierId(Long supplierId);

    List<PurchaseBill> findByStatus(String status);

    @Query("SELECT SUM(p.netAmount) FROM PurchaseBill p WHERE p.purchaseDate >= :startDate AND p.purchaseDate <= :endDate")
    Double sumByDateRange(LocalDate startDate, LocalDate endDate);
}
