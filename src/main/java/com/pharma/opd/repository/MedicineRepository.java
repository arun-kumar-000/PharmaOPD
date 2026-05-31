package com.pharma.opd.repository;

import com.pharma.opd.model.Medicine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDate;
import java.util.List;

public interface MedicineRepository extends JpaRepository<Medicine, Long> {
    List<Medicine> findByNameContainingIgnoreCaseOrGenericNameContainingIgnoreCase(String name, String generic);

    List<Medicine> findByCurrentStockLessThanEqual(int threshold);

    @Query("SELECT m FROM Medicine m WHERE m.expiryDate <= :expiryBefore")
    List<Medicine> findExpiringBefore(LocalDate expiryBefore);

    List<Medicine> findByCategory(String category);
}
