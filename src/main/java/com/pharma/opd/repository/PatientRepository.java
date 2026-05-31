package com.pharma.opd.repository;

import com.pharma.opd.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PatientRepository extends JpaRepository<Patient, Long> {
    List<Patient> findByNameContainingIgnoreCaseOrMobileContaining(String name, String mobile);

    boolean existsByUhid(String uhid);
}
