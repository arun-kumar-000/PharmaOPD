package com.pharma.opd.controller;

import com.pharma.opd.model.*;
import com.pharma.opd.repository.*;
import com.pharma.opd.service.PdfService;
import com.pharma.opd.service.StockService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayInputStream;
import java.util.*;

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
    @Autowired
    private MedicineBatchRepository batchRepository;
    @Autowired
    private PdfService pdfService;
    @Autowired
    private PriceFormulaRepository formulaRepository;
    @Autowired
    private StockService stockService;

    @GetMapping("/list")
    public String list(Model model) {
        model.addAttribute("entries", opdEntryRepository.findByStatusNotOrderByVisitDateDesc("CANCELLED"));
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
        model.addAttribute("formulas", formulaRepository.findByDeletedFalse());
        if (!doctors.isEmpty()) {
            Doctor firstDoc = doctors.get(0);
            entry.setDoctor(firstDoc);
            entry.setConsultationFees(firstDoc.getConsultationFees());
            model.addAttribute("defaultFee", firstDoc.getConsultationFees());
        }
        return "opd_entry";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute OpdEntry entry,
            @RequestParam(required = false) List<Long> medicineIds,
            @RequestParam(required = false) List<Long> batchIds,
            @RequestParam(required = false) List<Double> unitPrices,
            @RequestParam(required = false) List<Integer> quantities,
            @RequestParam(required = false) List<Double> itemDiscounts,
            @RequestParam(required = false, defaultValue = "0") Double finalDiscount) {

        // If editing: restore old stock first
        if (entry.getId() != null) {
            OpdEntry existing = opdEntryRepository.findById(entry.getId()).orElseThrow();
            if ("ACTIVE".equalsIgnoreCase(existing.getStatus())) {
                for (OpdMedicineItem oldItem : existing.getMedicines()) {
                    if (oldItem.getMedicine() != null) {
                        stockService.restoreStock(oldItem.getMedicine(), oldItem.getQuantity(),
                                oldItem.getBatchNumber());
                    }
                }
            }
            entry.getMedicines().clear();
            entry.setVisitDate(existing.getVisitDate());
            entry.setCreatedAt(existing.getCreatedAt());
            entry.setUhid(existing.getUhid());
            if (entry.getStatus() == null)
                entry.setStatus(existing.getStatus());
        }

        if (entry.getStatus() == null)
            entry.setStatus("ACTIVE");

        // Apply final-level discount
        entry.setDiscountAmount(finalDiscount != null ? finalDiscount : 0.0);

        // Handle medicines
        if (medicineIds != null && quantities != null) {
            for (int i = 0; i < medicineIds.size(); i++) {
                Medicine med = medicineRepository.findById(medicineIds.get(i)).orElse(null);
                if (med == null)
                    continue;

                OpdMedicineItem item = new OpdMedicineItem();
                item.setMedicine(med);
                item.setMedicineName(med.getName());
                item.setQuantity(quantities.get(i));

                // Batch lookup for pricing snapshot
                Long bId = (batchIds != null && i < batchIds.size()) ? batchIds.get(i) : null;
                MedicineBatch batch = null;
                if (bId != null && bId > 0) {
                    batch = batchRepository.findById(bId).orElse(null);
                }
                if (batch == null) {
                    // Fallback: pick earliest-expiry active batch
                    List<MedicineBatch> batches = batchRepository.findActiveBatchesByMedicineId(med.getId());
                    if (!batches.isEmpty())
                        batch = batches.get(0);
                }

                if (batch != null) {
                    item.setBatchNumber(batch.getBatchNumber());
                    item.setBatchId(batch.getId());
                    item.setMrp(batch.getMrp());
                    item.setPurchasePrice(batch.getPurchasePrice());
                    item.setGstPercent(batch.getGstPercent());
                }

                Double price = (unitPrices != null && i < unitPrices.size() && unitPrices.get(i) != null)
                        ? unitPrices.get(i)
                        : (batch != null ? batch.getSalePrice() : med.getSalePrice());
                item.setUnitPrice(price);

                Double discPct = (itemDiscounts != null && i < itemDiscounts.size()) ? itemDiscounts.get(i) : 0.0;
                item.setDiscountPct(discPct);
                item.calculateTotal();
                entry.getMedicines().add(item);

                if ("ACTIVE".equalsIgnoreCase(entry.getStatus())) {
                    String bn = (batch != null) ? batch.getBatchNumber() : med.getBatchNumber();
                    stockService.deductStock(med, quantities.get(i), bn);
                }
            }
        }

        // UHID Logic for new entries
        if (entry.getId() == null) {
            if (entry.getPatient() != null && entry.getPatient().getId() != null) {
                Patient fullPatient = patientRepository.findById(entry.getPatient().getId()).orElse(null);
                if (fullPatient != null) {
                    entry.setPatient(fullPatient);
                    entry.setUhid(fullPatient.getUhid());
                }
            } else if (entry.getTempPatientName() != null && !entry.getTempPatientName().isBlank()) {
                entry.setUhid("TEMP-" + System.currentTimeMillis() % 10000);
            }
        }

        entry.calculateTotals();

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
        model.addAttribute("formulas", formulaRepository.findByDeletedFalse());
        return "opd_entry";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        OpdEntry entry = opdEntryRepository.findById(id).orElseThrow();
        if ("ACTIVE".equalsIgnoreCase(entry.getStatus())) {
            for (OpdMedicineItem oldItem : entry.getMedicines()) {
                if (oldItem.getMedicine() != null) {
                    stockService.restoreStock(oldItem.getMedicine(), oldItem.getQuantity(), oldItem.getBatchNumber());
                }
            }
        }
        entry.setStatus("CANCELLED");
        opdEntryRepository.save(entry);
        return "redirect:/opd/list";
    }

    @GetMapping("/print/{id}")
    public ResponseEntity<InputStreamResource> print(@PathVariable Long id) {
        OpdEntry entry = opdEntryRepository.findById(id).orElseThrow();
        ByteArrayInputStream bis = pdfService.generateOpdBill(entry);
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition", "inline; filename=OPD_Bill_" + entry.getUhid() + ".pdf");
        return ResponseEntity.ok().headers(headers).contentType(MediaType.APPLICATION_PDF)
                .body(new InputStreamResource(bis));
    }

    @GetMapping("/api/patients")
    @ResponseBody
    public List<Patient> searchPatients(@RequestParam String q) {
        return patientRepository.findByDeletedFalseAndNameContainingIgnoreCaseOrDeletedFalseAndMobileContaining(q, q);
    }

    @GetMapping("/api/medicines")
    @ResponseBody
    public List<Medicine> searchMedicines(@RequestParam String q) {
        return medicineRepository
                .findByDeletedFalseAndNameContainingIgnoreCaseOrDeletedFalseAndGenericNameContainingIgnoreCase(q, q);
    }

    /** Returns all active batches for a given medicine, with full pricing data */
    @GetMapping("/api/batches/{medicineId}")
    @ResponseBody
    public List<Map<String, Object>> getBatches(@PathVariable Long medicineId) {
        List<MedicineBatch> batches = batchRepository.findActiveBatchesByMedicineId(medicineId);
        List<Map<String, Object>> result = new ArrayList<>();
        for (MedicineBatch b : batches) {
            if (b.totalStock() <= 0)
                continue;
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", b.getId());
            m.put("batchNumber", b.getBatchNumber());
            m.put("expiryDate", b.getExpiryDate() != null ? b.getExpiryDate().toString() : "");
            m.put("mrp", b.getMrp());
            m.put("salePrice", b.getSalePrice());
            m.put("purchasePrice", b.getPurchasePrice());
            m.put("gstPercent", b.getGstPercent());
            m.put("stock", b.totalStock());
            result.add(m);
        }
        return result;
    }
}
