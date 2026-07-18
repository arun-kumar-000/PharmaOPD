package com.pharma.opd.repository;

import com.pharma.opd.model.MedicineBatch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface MedicineBatchRepository extends JpaRepository<MedicineBatch, Long> {

    List<MedicineBatch> findByActiveTrue();

    List<MedicineBatch> findByMedicineIdOrderByExpiryDateAsc(Long medicineId);

    Optional<MedicineBatch> findByMedicineIdAndBatchNumber(Long medicineId, String batchNumber);

    List<MedicineBatch> findByPurchaseBillId(Long purchaseBillId);

    @Query("SELECT SUM(b.quantity + COALESCE(b.freeQuantity, 0)) FROM MedicineBatch b WHERE b.medicine.id = :medicineId AND b.active = true")
    Integer sumStockByMedicineId(Long medicineId);

    @Query("SELECT b FROM MedicineBatch b WHERE b.medicine.id = :medicineId AND b.active = true ORDER BY b.expiryDate ASC")
    List<MedicineBatch> findActiveBatchesByMedicineId(Long medicineId);

    /**
     * Returns [medicineId, totalStock] rows for ALL medicines that have active
     * batches
     */
    @Query("SELECT b.medicine.id, SUM(b.quantity + COALESCE(b.freeQuantity, 0)) FROM MedicineBatch b WHERE b.active = true GROUP BY b.medicine.id")
    List<Object[]> sumStockAllMedicines();
}
