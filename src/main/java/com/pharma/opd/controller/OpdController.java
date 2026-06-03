package com.pharma.opd.controller;

import com.pharma.opd.model.*;
import com.pharma.opd.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/opd")
public class OpdController {

    @Autowired
    private OpdEntryRepository opdEntryRepository;
    @Autowired
    private PatientRepository patientRepository;
    @Autowired
    private DoctorRepository doctorRepository;
    @Autowired
    private MedicineRepository medicineRepository;

    @GetMapping("/list")
    public String list(Model model) {
        model.addAttribute("entries", opdEntryRepository.findAllByOrderByVisitDateDesc());
        return "opd_list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        OpdEntry entry = new OpdEntry();
        entry.setStatus("ACTIVE");
        entry.setBillingStatus("UNPAID");

        List<Doctor> doctors = doctorRepository.findAll();
        model.addAttribute("entry", entry);
        model.addAttribute("doctors", doctors);
        // Default consultation fee from first doctor
        if (!doctors.isEmpty()) {
            model.addAttribute("defaultFee", doctors.get(0).getConsultationFees());
        } else {
            model.addAttribute("defaultFee", 0.0);
        }
        return "opd_entry";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute OpdEntry entry,
            @RequestParam(required = false) List<Long> medicineIds,
            @RequestParam(required = false) List<Integer> quantities) {

        // Handle medicines
        if (medicineIds != null && quantities != null) {
            for (int i = 0; i < medicineIds.size(); i++) {
                Medicine med = medicineRepository.findById(medicineIds.get(i)).orElse(null);
                if (med != null) {
                    OpdMedicineItem item = new OpdMedicineItem();
                    item.setMedicine(med);
                    item.setMedicineName(med.getName());
                    item.setQuantity(quantities.get(i));
                    item.setUnitPrice(med.getSalePrice());
                    item.calculateTotal();
                    entry.getMedicines().add(item);
                }
            }
        }

        // UHID Logic
        if (entry.getPatient() != null) {
            entry.setUhid(entry.getPatient().getUhid());
        } else if (entry.getTempPatientName() != null && !entry.getTempPatientName().isBlank()) {
            entry.setUhid("TEMP-" + System.currentTimeMillis() % 10000);
        }

        entry.calculateTotals();

        // Billing status logic
        if (entry.getPaidAmount() >= entry.getGrandTotal()) {
            entry.setBillingStatus("PAID");
        } else if (entry.getPaidAmount() > 0) {
            entry.setBillingStatus("PARTIAL");
        } else {
            entry.setBillingStatus("UNPAID");
        }

        opdEntryRepository.save(entry);
        return "redirect:/opd/list";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model) {
        OpdEntry entry = opdEntryRepository.findById(id).orElseThrow();
        model.addAttribute("entry", entry);
        model.addAttribute("doctors", doctorRepository.findAll());
        return "opd_entry";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        OpdEntry entry = opdEntryRepository.findById(id).orElseThrow();
        entry.setStatus("CANCELLED"); // Soft delete/return
        opdEntryRepository.save(entry);
        return "redirect:/opd/list";
    }

    // Helper APIs for dynamic front-end
    @GetMapping("/api/patients")
    @ResponseBody
    public List<Patient> searchPatients(@RequestParam String q) {
        return patientRepository.findByDeletedFalseAndNameContainingIgnoreCaseOrDeletedFalseAndMobileContaining(q, q);
    }

    @GetMapping("/api/medicines")
    @ResponseBody
    public List<Medicine> searchMedicines(@RequestParam String q) {
        return medicineRepository.findByNameContainingIgnoreCaseOrGenericNameContainingIgnoreCase(q, q);
    }
}
