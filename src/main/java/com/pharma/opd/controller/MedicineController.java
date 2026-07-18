package com.pharma.opd.controller;

import com.pharma.opd.model.Medicine;
import com.pharma.opd.model.MedicineBatch;
import com.pharma.opd.repository.MedicineBatchRepository;
import com.pharma.opd.repository.MedicineRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/medicines")
public class MedicineController {

    @Autowired
    private MedicineRepository medicineRepository;
    @Autowired
    private MedicineBatchRepository batchRepository;

    @GetMapping("/list")
    public String list(Model model) {
        List<Medicine> medicines = medicineRepository.findByDeletedFalse();

        // Build stockMap: medicineId → sum of active batch stock
        Map<Long, Integer> stockMap = new HashMap<>();
        for (Object[] row : batchRepository.sumStockAllMedicines()) {
            Long medId = ((Number) row[0]).longValue();
            int total = row[1] != null ? ((Number) row[1]).intValue() : 0;
            stockMap.put(medId, total);
        }

        // Sync medicine.currentStock with batch reality (persist only if changed)
        for (Medicine m : medicines) {
            int batchTotal = stockMap.getOrDefault(m.getId(), 0);
            if (!Integer.valueOf(batchTotal).equals(m.getCurrentStock())) {
                m.setCurrentStock(batchTotal);
                medicineRepository.save(m);
            }
        }

        model.addAttribute("medicines", medicines);
        model.addAttribute("stockMap", stockMap);
        // Low-stock: those whose batch total <= 10
        model.addAttribute("lowStockMedicines",
                medicineRepository.findByDeletedFalseAndCurrentStockLessThanEqual(10));
        model.addAttribute("expiringMedicines",
                medicineRepository.findExpiringBefore(LocalDate.now().plusWeeks(12)));
        return "medicine_list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("medicine", new Medicine());
        return "medicine_form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Medicine medicine) {
        medicineRepository.save(medicine);
        return "redirect:/medicines/list";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("medicine", medicineRepository.findById(id).orElseThrow());
        return "medicine_form";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        Medicine medicine = medicineRepository.findById(id).orElseThrow();
        medicine.setDeleted(true);
        medicineRepository.save(medicine);
        return "redirect:/medicines/list";
    }

    /** Batch list for a specific medicine */
    @GetMapping("/{id}/batches")
    public String batchList(@PathVariable Long id, Model model) {
        Medicine med = medicineRepository.findById(id).orElseThrow();
        List<MedicineBatch> batches = batchRepository.findByMedicineIdOrderByExpiryDateAsc(id);
        // Always use batch sum as the authoritative total
        Integer totalStock = batchRepository.sumStockByMedicineId(id);
        int total = totalStock != null ? totalStock : 0;
        long activeBatchCount = batches.stream().filter(MedicineBatch::isActive).count();

        // Sync medicine master record if drifted
        if (!Integer.valueOf(total).equals(med.getCurrentStock())) {
            med.setCurrentStock(total);
            medicineRepository.save(med);
        }

        model.addAttribute("medicine", med);
        model.addAttribute("batches", batches);
        model.addAttribute("totalStock", total);
        model.addAttribute("activeBatchCount", activeBatchCount);
        model.addAttribute("today", LocalDate.now());
        model.addAttribute("warnDate", LocalDate.now().plusDays(90));
        return "medicine_batches";
    }

    @GetMapping("/api/search")
    @ResponseBody
    public List<Medicine> apiSearch(@RequestParam String q) {
        if (q == null || q.isBlank())
            return medicineRepository.findByDeletedFalse();
        return medicineRepository.searchAll(q);
    }
}
