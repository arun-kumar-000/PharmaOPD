package com.pharma.opd.controller;

import com.pharma.opd.model.Medicine;
import com.pharma.opd.repository.MedicineRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/medicines")
public class MedicineController {

    @Autowired
    private MedicineRepository medicineRepository;

    @GetMapping("/list")
    public String list(@RequestParam(required = false) String search, Model model) {
        List<Medicine> medicines;
        if (search != null && !search.isBlank()) {
            medicines = medicineRepository.findByNameContainingIgnoreCaseOrGenericNameContainingIgnoreCase(search,
                    search);
        } else {
            medicines = medicineRepository.findAll();
        }
        List<Medicine> lowStock = medicineRepository.findByCurrentStockLessThanEqual(10);
        List<Medicine> expiring = medicineRepository.findExpiringBefore(LocalDate.now().plusDays(90));
        model.addAttribute("medicines", medicines);
        model.addAttribute("lowStockCount", lowStock.size());
        model.addAttribute("expiringCount", expiring.size());
        model.addAttribute("search", search);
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
        medicineRepository.deleteById(id);
        return "redirect:/medicines/list";
    }

    @GetMapping("/api/search")
    @ResponseBody
    public List<Medicine> apiSearch(@RequestParam String q) {
        return medicineRepository.findByNameContainingIgnoreCaseOrGenericNameContainingIgnoreCase(q, q);
    }
}
