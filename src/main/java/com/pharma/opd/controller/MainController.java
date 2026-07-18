package com.pharma.opd.controller;

import com.pharma.opd.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Controller
public class MainController {

    @Autowired
    private PatientRepository patientRepository;
    @Autowired
    private DoctorRepository doctorRepository;
    @Autowired
    private MedicineRepository medicineRepository;
    @Autowired
    private SaleRepository saleRepository;

    @GetMapping("/")
    public String index(Model model) {
        return dashboard(model);
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        // Core stats
        model.addAttribute("totalPatients", patientRepository.countByDeletedFalse());
        model.addAttribute("totalDoctors", doctorRepository.count());
        model.addAttribute("totalMedicines", medicineRepository.countByDeletedFalse());

        // Sales stats
        LocalDateTime startOfDay = LocalDateTime.of(LocalDate.now(), LocalTime.MIDNIGHT);
        LocalDateTime endOfDay = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);
        Double todaySales = saleRepository.sumPaidSales(startOfDay, endOfDay);
        model.addAttribute("todaySales", todaySales != null ? todaySales : 0.0);

        // Alerts
        model.addAttribute("lowStockMedicines", medicineRepository.findByDeletedFalseAndCurrentStockLessThanEqual(10));
        model.addAttribute("expiringMedicines", medicineRepository.findExpiringBefore(LocalDate.now().plusDays(90)));

        // Recent registrations
        model.addAttribute("recentPatients", patientRepository.findByDeletedFalse());

        return "dashboard";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }
}
