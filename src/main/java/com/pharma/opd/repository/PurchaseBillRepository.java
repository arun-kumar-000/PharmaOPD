package com.pharma.opd.repository;

import com.pharma.opd.model.PurchaseBill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

public interface PurchaseBillRepository extends JpaRepository<PurchaseBill, Long> {
    List<PurchaseBill> findByDeletedFalse();

    List<PurchaseBill> findByDeletedFalseAndSupplierId(Long supplierId);

    List<PurchaseBill> findByDeletedFalseAndStatus(String status);

    List<PurchaseBill> findByDeletedFalseAndType(String type);

    long countByReferenceInvoiceIdAndDeletedFalse(Long refId);

    @Query("SELECT SUM(p.netAmount) FROM PurchaseBill p WHERE p.deleted = false AND p.type = 'INVOICE' AND p.purchaseDate >= :startDate AND p.purchaseDate <= :endDate")
    Double sumByDateRange(LocalDate startDate, LocalDate endDate);

    @Query("SELECT DISTINCT p.referenceInvoiceId FROM PurchaseBill p WHERE p.deleted = false AND p.referenceInvoiceId IS NOT NULL")
    Set<Long> findAllReferencedBillIds();

    List<PurchaseBill> findByPurchaseDateBetweenAndDeletedFalse(LocalDate start, LocalDate end);
}
