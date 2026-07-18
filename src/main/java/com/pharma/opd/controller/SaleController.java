package com.pharma.opd.controller;

import com.pharma.opd.model.Sale;
import com.pharma.opd.model.Medicine;
import com.pharma.opd.repository.MedicineRepository;
import com.pharma.opd.repository.SaleRepository;
import com.pharma.opd.service.SaleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Controller
@RequestMapping("/sales")
public class SaleController {

    @Autowired
    private SaleService saleService;
    @Autowired
    private SaleRepository saleRepository;
    @Autowired
    private MedicineRepository medicineRepository;

    @Value("${pharma.company.name:PharmaOPD Clinic}")
    private String companyName;

    @Value("${pharma.company.gstin:27AABCP1234A1Z5}")
    private String companyGstin;

    @GetMapping("/list")
    public String list(Model model) {
        model.addAttribute("sales", saleRepository.findByDeletedFalseOrderBySaleDateDesc());
        return "sale_list";
    }

    @GetMapping("/pos")
    public String pos(Model model) {
        return "pos_billing";
    }

    @GetMapping("/view/{id}")
    public String view(@PathVariable Long id, Model model) {
        Sale sale = saleRepository.findById(id).orElseThrow();
        model.addAttribute("sale", sale);
        model.addAttribute("companyName", companyName);
        model.addAttribute("companyGstin", companyGstin);
        return "sale_view";
    }

    @GetMapping("/print/{id}")
    public String print(@PathVariable Long id, Model model) {
        Sale sale = saleRepository.findById(id).orElseThrow();
        model.addAttribute("sale", sale);
        model.addAttribute("companyName", companyName);
        model.addAttribute("companyGstin", companyGstin);
        return "sale_print";
    }

    @PostMapping("/save")
    @ResponseBody
    public Long save(@RequestBody Sale sale) {
        Sale saved = saleService.saveSale(sale);
        return saved.getId();
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        saleService.deleteSale(id);
        return "redirect:/sales/list";
    }

    @GetMapping("/api/search")
    @ResponseBody
    public List<Medicine> search(@RequestParam String term) {
        return medicineRepository.searchAll(term);
    }
}
