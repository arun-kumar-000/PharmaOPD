package com.pharma.opd.repository;

import com.pharma.opd.model.Medicine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface MedicineRepository extends JpaRepository<Medicine, Long> {

        List<Medicine> findByDeletedFalse();

        List<Medicine> findByDeletedFalseAndNameContainingIgnoreCaseOrDeletedFalseAndGenericNameContainingIgnoreCase(
                        String name, String generic);

        List<Medicine> findByDeletedFalseAndCurrentStockLessThanEqual(int threshold);

        @Query("SELECT m FROM Medicine m WHERE m.deleted = false AND m.expiryDate <= :expiryBefore")
        List<Medicine> findExpiringBefore(LocalDate expiryBefore);

        List<Medicine> findByDeletedFalseAndCategory(String category);

        long countByDeletedFalse();

        Optional<Medicine> findByDeletedFalseAndBarcode(String barcode);

        // Full-text search across name, generic, brand, barcode, category
        @Query("SELECT m FROM Medicine m WHERE m.deleted = false AND (" +
                        "LOWER(m.name) LIKE LOWER(CONCAT('%',:q,'%')) OR " +
                        "LOWER(m.genericName) LIKE LOWER(CONCAT('%',:q,'%')) OR " +
                        "LOWER(m.brandName) LIKE LOWER(CONCAT('%',:q,'%')) OR " +
                        "LOWER(m.barcode) LIKE LOWER(CONCAT('%',:q,'%')) OR " +
                        "LOWER(m.saltComposition) LIKE LOWER(CONCAT('%',:q,'%')) OR " +
                        "LOWER(m.manufacturer) LIKE LOWER(CONCAT('%',:q,'%')) OR " +
                        "LOWER(m.category) LIKE LOWER(CONCAT('%',:q,'%')))")
        List<Medicine> searchAll(@Param("q") String q);
}
