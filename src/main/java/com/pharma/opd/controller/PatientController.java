package com.pharma.opd.controller;

import com.pharma.opd.model.Patient;
import com.pharma.opd.repository.PatientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@Controller
@RequestMapping("/patients")
public class PatientController {

    @Autowired
    private PatientRepository patientRepository;

    private static final AtomicInteger uhidCounter = new AtomicInteger(1000);

    @GetMapping("/list")
    public String list(@RequestParam(required = false) String search, Model model) {
        List<Patient> patients;
        if (search != null && !search.isBlank()) {
            patients = patientRepository
                    .findByDeletedFalseAndNameContainingIgnoreCaseOrDeletedFalseAndMobileContaining(search, search);
        } else {
            patients = patientRepository.findByDeletedFalse();
        }
        model.addAttribute("patients", patients);
        model.addAttribute("search", search);
        return "patient_list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("patient", new Patient());
        return "patient_form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Patient patient) {
        if (patient.getUhid() == null || patient.getUhid().isBlank()) {
            patient.setUhid("UHID-" + uhidCounter.getAndIncrement());
        }
        patientRepository.save(patient);
        return "redirect:/patients/list";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model) {
        Patient patient = patientRepository.findById(id).orElseThrow();
        model.addAttribute("patient", patient);
        return "patient_form";
    }

    @GetMapping("/view/{id}")
    public String view(@PathVariable Long id, Model model) {
        Patient patient = patientRepository.findById(id).orElseThrow();
        model.addAttribute("patient", patient);
        return "patient_view";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        Patient patient = patientRepository.findById(id).orElseThrow();
        patient.setDeleted(true);
        patientRepository.save(patient);
        return "redirect:/patients/list";
    }

    @GetMapping("/api/search")
    @ResponseBody
    public List<Patient> searchApi(@RequestParam String q) {
        return patientRepository.findByDeletedFalseAndNameContainingIgnoreCaseOrDeletedFalseAndMobileContaining(q, q);
    }
}
