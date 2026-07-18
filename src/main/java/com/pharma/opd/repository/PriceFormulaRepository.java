package com.pharma.opd.repository;

import com.pharma.opd.model.PriceFormula;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PriceFormulaRepository extends JpaRepository<PriceFormula, Long> {
    List<PriceFormula> findByDeletedFalse();

    Optional<PriceFormula> findByDeletedFalseAndDefaultFormulaTrue();
}
