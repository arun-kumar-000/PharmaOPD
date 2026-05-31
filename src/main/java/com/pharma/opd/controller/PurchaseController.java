package com.pharma.opd.controller;

import com.pharma.opd.model.*;
import com.pharma.opd.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/purchase")
public class PurchaseController {
    @Autowired
    private PurchaseBillRepository purchaseBillRepository;
    @Autowired
    private SupplierRepository supplierRepository;
    @Autowired
    private MedicineRepository medicineRepository;

    @GetMapping("/list")
    public String list(Model model) {
        model.addAttribute("bills", purchaseBillRepository.findAll());
        return "purchase_list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("bill", new PurchaseBill());
        model.addAttribute("suppliers", supplierRepository.findByActiveTrue());
        model.addAttribute("medicines", medicineRepository.findAll());
        return "purchase_entry";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute PurchaseBill bill) {
        if (bill.getItems() != null) {
            for (PurchaseBillItem item : bill.getItems()) {
                item.setPurchaseBill(bill);
                // Auto-update stock
                Medicine med = medicineRepository.findById(item.getMedicine().getId()).orElse(null);
                if (med != null) {
                    int newStock = (med.getCurrentStock() == null ? 0 : med.getCurrentStock()) + item.getQuantity();
                    if (item.getFreeQuantity() != null)
                        newStock += item.getFreeQuantity();
                    med.setCurrentStock(newStock);
                    med.setBatchNumber(item.getBatchNumber());
                    if (item.getExpiryDate() != null)
                        med.setExpiryDate(item.getExpiryDate());
                    medicineRepository.save(med);
                }
            }
        }
        purchaseBillRepository.save(bill);
        return "redirect:/purchase/list";
    }
}
