package com.pharma.opd.service;

import com.pharma.opd.model.Patient;
import com.pharma.opd.repository.PatientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.UUID;

@Service
public class PatientService {

    @Autowired
    private PatientRepository patientRepository;

    public List<Patient> listAll() {
        return patientRepository.findAll();
    }

    public Patient save(Patient patient) {
        if (patient.getUhid() == null) {
            patient.setUhid("P-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }
        return patientRepository.save(patient);
    }

    public Patient get(Long id) {
        return patientRepository.findById(id).orElse(null);
    }

    public void delete(Long id) {
        patientRepository.deleteById(id);
    }
}
