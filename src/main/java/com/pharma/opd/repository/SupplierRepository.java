package com.pharma.opd.repository;

import com.pharma.opd.model.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SupplierRepository extends JpaRepository<Supplier, Long> {
    List<Supplier> findByActiveTrue();

    List<Supplier> findByNameContainingIgnoreCase(String name);
}
