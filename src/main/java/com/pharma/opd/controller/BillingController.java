package com.pharma.opd.controller;

import com.pharma.opd.model.Sale;
import com.pharma.opd.model.Medicine;
import com.pharma.opd.repository.MedicineRepository;
import com.pharma.opd.service.SaleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Controller
@RequestMapping("/billing")
public class BillingController {

    @Autowired
    private SaleService saleService;
    @Autowired
    private MedicineRepository medicineRepository;

    @GetMapping("/pos")
    public String pos(Model model) {
        return "pos_billing";
    }

    @GetMapping("/api/search")
    @ResponseBody
    public List<Medicine> search(@RequestParam String term) {
        // In a real app, use a custom repository method for 'like' search
        return medicineRepository.findAll();
    }

    @PostMapping("/save")
    @ResponseBody
    public String save(@RequestBody Sale sale) {
        try {
            saleService.saveSale(sale);
            return "SUCCESS";
        } catch (Exception e) {
            return "ERROR: " + e.getMessage();
        }
    }
}
