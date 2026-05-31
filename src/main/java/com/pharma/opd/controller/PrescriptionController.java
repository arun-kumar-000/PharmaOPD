package com.pharma.opd.controller;

import com.pharma.opd.model.*;
import com.pharma.opd.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Controller
@RequestMapping("/prescriptions")
public class PrescriptionController {

    @Autowired
    private PrescriptionRepository prescriptionRepository;
    @Autowired
    private PatientRepository patientRepository;
    @Autowired
    private DoctorRepository doctorRepository;

    @GetMapping("/new/{patientId}")
    public String newForm(@PathVariable Long patientId, Model model) {
        model.addAttribute("prescription", new Prescription());
        model.addAttribute("patient", patientRepository.findById(patientId).orElseThrow());
        model.addAttribute("doctors", doctorRepository.findAll());
        return "prescription_write";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Prescription prescription) {
        if (prescription.getItems() != null) {
            for (PrescriptionItem item : prescription.getItems()) {
                item.setPrescription(prescription);
            }
        }
        prescriptionRepository.save(prescription);
        return "redirect:/patients/view/" + prescription.getPatient().getId();
    }

    @GetMapping("/print/{id}")
    public String print(@PathVariable Long id, Model model) {
        model.addAttribute("prescription", prescriptionRepository.findById(id).orElseThrow());
        return "prescription_print";
    }
}
