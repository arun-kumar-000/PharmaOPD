package com.pharma.opd.controller;

import com.pharma.opd.model.*;
import com.pharma.opd.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Controller
@RequestMapping("/suppliers")
public class SupplierController {
    @Autowired
    private SupplierRepository supplierRepository;

    @GetMapping("/list")
    public String list(Model model) {
        model.addAttribute("suppliers", supplierRepository.findByDeletedFalse());
        return "supplier_list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("supplier", new Supplier());
        return "supplier_form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Supplier supplier) {
        supplierRepository.save(supplier);
        return "redirect:/suppliers/list";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("supplier", supplierRepository.findById(id).orElseThrow());
        return "supplier_form";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        Supplier supplier = supplierRepository.findById(id).orElseThrow();
        supplier.setDeleted(true);
        supplierRepository.save(supplier);
        return "redirect:/suppliers/list";
    }
}
