package com.pharma.opd.controller;

import com.pharma.opd.model.PriceFormula;
import com.pharma.opd.repository.PriceFormulaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/price-formula")
public class PriceFormulaController {

    @Autowired
    private PriceFormulaRepository formulaRepository;

    // ── LIST PAGE ─────────────────────────────────────────────────────────────
    @GetMapping
    public String list(Model model) {
        model.addAttribute("formulas", formulaRepository.findByDeletedFalse());
        model.addAttribute("newFormula", new PriceFormula());
        return "price_formula";
    }

    // ── SAVE (create or update) ───────────────────────────────────────────────
    @PostMapping("/save")
    public String save(@ModelAttribute PriceFormula formula) {
        // Auto-generate name if blank
        if (formula.getName() == null || formula.getName().isBlank()) {
            formula.setName(formula.describe());
        }
        // If this is set as default, unset all others first
        if (formula.isDefaultFormula()) {
            formulaRepository.findByDeletedFalse().forEach(f -> {
                if (!f.getId().equals(formula.getId())) {
                    f.setDefaultFormula(false);
                    formulaRepository.save(f);
                }
            });
        }
        formulaRepository.save(formula);
        return "redirect:/price-formula";
    }

    // ── SET DEFAULT ───────────────────────────────────────────────────────────
    @PostMapping("/set-default/{id}")
    public String setDefault(@PathVariable Long id) {
        formulaRepository.findByDeletedFalse().forEach(f -> {
            f.setDefaultFormula(f.getId().equals(id));
            formulaRepository.save(f);
        });
        return "redirect:/price-formula";
    }

    // ── DELETE ────────────────────────────────────────────────────────────────
    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        formulaRepository.findById(id).ifPresent(f -> {
            f.setDeleted(true);
            formulaRepository.save(f);
        });
        return "redirect:/price-formula";
    }

    // ── API: get all active formulas (for purchase entry dropdown) ────────────
    @GetMapping("/api/all")
    @ResponseBody
    public List<PriceFormula> apiAll() {
        return formulaRepository.findByDeletedFalse();
    }

    // ── API: compute sale price using a formula ───────────────────────────────
    @GetMapping("/api/compute")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> apiCompute(
            @RequestParam Long formulaId,
            @RequestParam(defaultValue = "0") double purchasePrice,
            @RequestParam(defaultValue = "0") double mrp) {

        return formulaRepository.findById(formulaId)
                .map(f -> {
                    double salePrice = f.compute(purchasePrice, mrp);
                    return ResponseEntity.ok(Map.<String, Object>of(
                            "salePrice", Math.round(salePrice * 100.0) / 100.0,
                            "formula", f.describe()));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // ── API: get default formula ──────────────────────────────────────────────
    @GetMapping("/api/default")
    @ResponseBody
    public ResponseEntity<PriceFormula> apiDefault() {
        return formulaRepository.findByDeletedFalseAndDefaultFormulaTrue()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.noContent().build());
    }
}
