package com.pharma.opd.repository;

import com.pharma.opd.model.OpdMedicineItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OpdMedicineItemRepository extends JpaRepository<OpdMedicineItem, Long> {
}
