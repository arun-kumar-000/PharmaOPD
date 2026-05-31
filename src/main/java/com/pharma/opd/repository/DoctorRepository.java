package com.pharma.opd.repository;

import com.pharma.opd.model.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {
    List<Doctor> findByActiveTrue();

    List<Doctor> findBySpecializationContainingIgnoreCase(String specialization);
}
