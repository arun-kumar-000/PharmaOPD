package com.pharma.opd.controller;

import com.pharma.opd.model.*;
import com.pharma.opd.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Controller
@RequestMapping("/purchase")
public class PurchaseController {

    @Autowired
    private PurchaseBillRepository purchaseBillRepository;
    @Autowired
    private SupplierRepository supplierRepository;
    @Autowired
    private MedicineRepository medicineRepository;
    @Autowired
    private MedicineBatchRepository batchRepository;

    @Value("${pharma.company.state:Maharashtra}")
    private String companyState;

    @Value("${pharma.company.name:PharmaOPD Clinic}")
    private String companyName;

    @Value("${pharma.company.gstin:27AABCP1234A1Z5}")
    private String companyGstin;

    // ─── LIST ────────────────────────────────────────────────────────────────

    @GetMapping("/list")
    public String list(Model model) {
        List<PurchaseBill> bills = purchaseBillRepository.findByDeletedFalse();
        model.addAttribute("bills", bills);
        model.addAttribute("invoices", bills.stream().filter(b -> "INVOICE".equals(b.getType())).toList());
        model.addAttribute("orders", bills.stream().filter(b -> "PURCHASE_ORDER".equals(b.getType())).toList());
        model.addAttribute("creditNotes", bills.stream().filter(b -> "CREDIT_NOTE".equals(b.getType())).toList());
        model.addAttribute("returns", bills.stream().filter(b -> "RETURN".equals(b.getType())).toList());
        model.addAttribute("referencedIds", purchaseBillRepository.findAllReferencedBillIds());
        return "purchase_list";
    }

    // ─── NEW PO ─────────────────────────────────────────────────────────────
    // Entry point: always start from PO

    @GetMapping("/new-po")
    public String newPO(Model model) {
        PurchaseBill bill = new PurchaseBill();
        bill.setType("PURCHASE_ORDER");
        bill.setPurchaseDate(LocalDate.now());
        bill.setInvoiceDate(LocalDate.now());
        bill.setPurchaseOrderNumber("PO-" + System.currentTimeMillis() % 1000000);
        populateFormModel(model, bill);
        model.addAttribute("formTitle", "New Purchase Order");
        model.addAttribute("workflowStep", "PO");
        return "purchase_entry";
    }

    // ─── CONVERT PO → INVOICE ──────────────────────────────────────────────

    @GetMapping("/convert-invoice/{poId}")
    public String convertToInvoice(@PathVariable Long poId, Model model) {
        PurchaseBill po = purchaseBillRepository.findById(poId).orElseThrow();
        if (!"PURCHASE_ORDER".equals(po.getType())) {
            return "redirect:/purchase/list";
        }

        // Create invoice pre-filled from PO
        PurchaseBill invoice = new PurchaseBill();
        invoice.setType("INVOICE");
        invoice.setSupplier(po.getSupplier());
        invoice.setPurchaseDate(LocalDate.now());
        invoice.setInvoiceDate(LocalDate.now());
        invoice.setReferenceInvoiceId(po.getId());
        invoice.setReferenceInvoiceNumber(po.getPurchaseOrderNumber());
        invoice.setRemarks("Converted from PO: " + po.getPurchaseOrderNumber());
        invoice.setGstType(po.getGstType());
        invoice.setSupplierState(po.getSupplierState());
        // Copy items from PO
        for (PurchaseBillItem poItem : po.getItems()) {
            PurchaseBillItem item = new PurchaseBillItem();
            item.setPurchaseBill(invoice);
            item.setMedicine(poItem.getMedicine());
            item.setMedicineName(poItem.getMedicineName());
            item.setHsnCode(poItem.getHsnCode());
            item.setBatchNumber(poItem.getBatchNumber());
            item.setExpiryDate(poItem.getExpiryDate());
            item.setManufacturingDate(poItem.getManufacturingDate());
            item.setQuantity(poItem.getQuantity());
            item.setFreeQuantity(poItem.getFreeQuantity());
            item.setPurchasePrice(poItem.getPurchasePrice());
            item.setMrp(poItem.getMrp());
            item.setSalePrice(poItem.getSalePrice());
            item.setDiscountPercent(poItem.getDiscountPercent());
            item.setGstPercent(poItem.getGstPercent());
            item.setGstType(poItem.getGstType());
            invoice.getItems().add(item);
        }

        // Mark PO as received
        po.setStatus("RECEIVED");
        purchaseBillRepository.save(po);

        populateFormModel(model, invoice);
        model.addAttribute("formTitle", "Tax Invoice (from PO: " + po.getPurchaseOrderNumber() + ")");
        model.addAttribute("workflowStep", "INVOICE");
        model.addAttribute("sourcePoId", poId);
        return "purchase_entry";
    }

    // ─── CREATE RETURN FROM INVOICE ────────────────────────────────────────

    @GetMapping("/create-return/{invoiceId}")
    public String createReturn(@PathVariable Long invoiceId, Model model) {
        PurchaseBill inv = purchaseBillRepository.findById(invoiceId).orElseThrow();
        if (!"INVOICE".equals(inv.getType()))
            return "redirect:/purchase/list";

        PurchaseBill ret = new PurchaseBill();
        ret.setType("RETURN");
        ret.setSupplier(inv.getSupplier());
        ret.setPurchaseDate(LocalDate.now());
        ret.setInvoiceDate(LocalDate.now());
        ret.setReferenceInvoiceId(inv.getId());
        ret.setReferenceInvoiceNumber(inv.getSupplierInvoiceNumber() != null
                ? inv.getSupplierInvoiceNumber()
                : "#" + inv.getId());
        ret.setGstType(inv.getGstType());
        ret.setSupplierState(inv.getSupplierState());

        // Copy items (user will edit quantities)
        for (PurchaseBillItem src : inv.getItems()) {
            PurchaseBillItem item = new PurchaseBillItem();
            item.setPurchaseBill(ret);
            item.setMedicine(src.getMedicine());
            item.setMedicineName(src.getMedicineName());
            item.setHsnCode(src.getHsnCode());
            item.setBatchNumber(src.getBatchNumber());
            item.setExpiryDate(src.getExpiryDate());
            item.setManufacturingDate(src.getManufacturingDate());
            item.setQuantity(src.getQuantity());
            item.setFreeQuantity(src.getFreeQuantity());
            item.setPurchasePrice(src.getPurchasePrice());
            item.setMrp(src.getMrp());
            item.setSalePrice(src.getSalePrice());
            item.setDiscountPercent(src.getDiscountPercent());
            item.setGstPercent(src.getGstPercent());
            item.setGstType(src.getGstType());
            ret.getItems().add(item);
        }

        populateFormModel(model, ret);
        model.addAttribute("formTitle", "Return to Supplier (Ref: " + ret.getReferenceInvoiceNumber() + ")");
        model.addAttribute("workflowStep", "RETURN");
        model.addAttribute("sourceInvoiceId", invoiceId);
        return "purchase_entry";
    }

    // ─── CREATE CREDIT NOTE FROM INVOICE ──────────────────────────────────

    @GetMapping("/create-credit-note/{invoiceId}")
    public String createCreditNote(@PathVariable Long invoiceId, Model model) {
        PurchaseBill inv = purchaseBillRepository.findById(invoiceId).orElseThrow();
        if (!"INVOICE".equals(inv.getType()))
            return "redirect:/purchase/list";

        PurchaseBill cn = new PurchaseBill();
        cn.setType("CREDIT_NOTE");
        cn.setSupplier(inv.getSupplier());
        cn.setPurchaseDate(LocalDate.now());
        cn.setInvoiceDate(LocalDate.now());
        cn.setReferenceInvoiceId(inv.getId());
        cn.setReferenceInvoiceNumber(inv.getSupplierInvoiceNumber() != null
                ? inv.getSupplierInvoiceNumber()
                : "#" + inv.getId());
        cn.setGstType(inv.getGstType());
        cn.setSupplierState(inv.getSupplierState());

        populateFormModel(model, cn);
        model.addAttribute("formTitle", "Credit Note (Ref: " + cn.getReferenceInvoiceNumber() + ")");
        model.addAttribute("workflowStep", "CREDIT_NOTE");
        model.addAttribute("sourceInvoiceId", invoiceId);
        return "purchase_entry";
    }

    // ─── EDIT (restricted — only edit if not yet converted/returned) ────────

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model) {
        PurchaseBill bill = purchaseBillRepository.findById(id).orElseThrow();
        populateFormModel(model, bill);
        model.addAttribute("formTitle", typeLabel(bill.getType()) + " — Edit");
        model.addAttribute("workflowStep", bill.getType());
        return "purchase_entry";
    }

    // ─── VIEW / DETAIL ───────────────────────────────────────────────────────

    @GetMapping("/view/{id}")
    public String view(@PathVariable Long id, Model model) {
        PurchaseBill bill = purchaseBillRepository.findById(id).orElseThrow();
        model.addAttribute("bill", bill);
        model.addAttribute("companyState", companyState);
        model.addAttribute("companyName", companyName);
        model.addAttribute("companyGstin", companyGstin);
        return "purchase_view";
    }

    // ─── PRINT (PDF-ready) ────────────────────────────────────────────────────

    @GetMapping("/print/{id}")
    public String print(@PathVariable Long id, Model model) {
        PurchaseBill bill = purchaseBillRepository.findById(id).orElseThrow();
        model.addAttribute("bill", bill);
        model.addAttribute("companyState", companyState);
        model.addAttribute("companyName", companyName);
        model.addAttribute("companyGstin", companyGstin);
        model.addAttribute("printDate", LocalDateTime.now());
        return "purchase_print";
    }

    // ─── SAVE (Create / Update) ───────────────────────────────────────────────

    @PostMapping("/save")
    public String save(
            @ModelAttribute PurchaseBill bill,
            @RequestParam(required = false) List<Long> medicineIds,
            @RequestParam(required = false) List<String> batchNumbers,
            @RequestParam(required = false) List<String> expiryDates,
            @RequestParam(required = false) List<String> mfgDates,
            @RequestParam(required = false) List<Integer> quantities,
            @RequestParam(required = false) List<Integer> freeQuantities,
            @RequestParam(required = false) List<Double> purchasePrices,
            @RequestParam(required = false) List<Double> mrps,
            @RequestParam(required = false) List<Double> salePrices,
            @RequestParam(required = false) List<Double> discPercents,
            @RequestParam(required = false) List<Double> gstPercents) {

        List<MedicineBatch> batchesToLink = new ArrayList<>();
        boolean isEdit = bill.getId() != null;

        // ── For edit: remove old batches (syncStock will fix totals after new ones
        // saved) ──────
        if (isEdit) {
            Set<Long> affectedMedIds = new HashSet<>();
            List<MedicineBatch> oldBatches = batchRepository.findByPurchaseBillId(bill.getId());
            for (MedicineBatch old : oldBatches) {
                affectedMedIds.add(old.getMedicine().getId());
                batchRepository.delete(old);
            }
            // Sync after removal so stock is correct before new batches are added
            for (Long medId : affectedMedIds) {
                medicineRepository.findById(medId).ifPresent(this::syncStock);
            }
        }

        // ── Determine GST type ───────────────────────────────────────────────
        bill.resolveGstType(companyState);

        // ── Clear & rebuild items ─────────────────────────────────────────────
        bill.getItems().clear();

        if (medicineIds != null) {
            for (int i = 0; i < medicineIds.size(); i++) {
                Medicine med = medicineRepository.findById(medicineIds.get(i)).orElse(null);
                if (med == null)
                    continue;

                String batchNo = get(batchNumbers, i);
                Integer qty = get(quantities, i);
                Integer freeQty = get(freeQuantities, i);
                Double pp = get(purchasePrices, i);
                Double mrp = get(mrps, i);
                Double sp = get(salePrices, i);
                Double discPct = get(discPercents, i);
                Double gstPct = get(gstPercents, i);
                LocalDate expiry = parseDate(get(expiryDates, i));
                LocalDate mfg = parseDate(get(mfgDates, i));

                PurchaseBillItem item = new PurchaseBillItem();
                item.setPurchaseBill(bill);
                item.setMedicine(med);
                item.setMedicineName(med.getName());
                item.setHsnCode(med.getHsnCode());
                item.setBatchNumber(batchNo);
                item.setExpiryDate(expiry);
                item.setManufacturingDate(mfg);
                item.setQuantity(qty);
                item.setFreeQuantity(freeQty);
                item.setPurchasePrice(pp);
                item.setMrp(mrp);
                item.setSalePrice(sp);
                item.setDiscountPercent(discPct);
                item.setGstPercent(gstPct);
                item.setGstType(bill.getGstType());
                item.calculateAmounts();
                bill.getItems().add(item);

                // Update master prices
                if (sp != null && sp > 0)
                    med.setSalePrice(sp);
                if (mrp != null && mrp > 0)
                    med.setMrp(mrp);
                if (pp != null && pp > 0)
                    med.setPurchasePrice(pp);
                if (batchNo != null && !batchNo.isBlank())
                    med.setBatchNumber(batchNo);
                if (expiry != null)
                    med.setExpiryDate(expiry);

                medicineRepository.save(med);

                // Track created/updated batches for this bill
                if ("INVOICE".equals(bill.getType()) || "RETURN".equals(bill.getType())) {
                    MedicineBatch batch = null;
                    if (batchNo != null && !batchNo.isBlank()) {
                        batch = batchRepository.findByMedicineIdAndBatchNumber(med.getId(), batchNo).orElse(null);
                    }
                    if (batch == null) {
                        batch = new MedicineBatch();
                        batch.setMedicine(med);
                        batch.setBatchNumber(batchNo);
                    }
                    batch.setManufacturingDate(mfg);
                    batch.setExpiryDate(expiry);
                    batch.setPurchasePrice(pp);
                    batch.setMrp(mrp);
                    batch.setSalePrice(sp);
                    batch.setGstPercent(gstPct);
                    batch.setSupplier(bill.getSupplier());
                    batch.setActive(true);

                    if ("INVOICE".equals(bill.getType())) {
                        batch.setQuantity(
                                (batch.getQuantity() != null ? batch.getQuantity() : 0) + (qty != null ? qty : 0));
                        batch.setFreeQuantity(
                                (batch.getFreeQuantity() != null ? batch.getFreeQuantity() : 0)
                                        + (freeQty != null ? freeQty : 0));
                    } else if ("RETURN".equals(bill.getType())) {
                        int toDeduct = (qty != null ? qty : 0) + (freeQty != null ? freeQty : 0);
                        int oldQty = batch.getQuantity() != null ? batch.getQuantity() : 0;
                        batch.setQuantity(Math.max(0, oldQty - toDeduct));
                    }

                    // We will set the purchaseBillId after saving the bill
                    MedicineBatch savedBatch = batchRepository.save(batch);
                    batchesToLink.add(savedBatch);
                    // Sync stock from batch sum — single source of truth
                    syncStock(med);
                }
            }
        }

        // ── Auto-number & Totals ─────────────────────────────────────────────
        bill.calculateTotals();
        autoNumber(bill);

        if (bill.getCreditDays() != null && bill.getCreditDays() > 0 && bill.getInvoiceDate() != null) {
            bill.setDueDate(bill.getInvoiceDate().plusDays(bill.getCreditDays()));
        }

        PurchaseBill saved = purchaseBillRepository.save(bill);

        // Stamp bill id on batches processed in this request
        for (MedicineBatch b : batchesToLink) {
            b.setPurchaseBillId(saved.getId());
            batchRepository.save(b);
        }

        return "redirect:/purchase/list";
    }

    // ─── SOFT DELETE ─────────────────────────────────────────────────────────

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        PurchaseBill bill = purchaseBillRepository.findById(id).orElseThrow();

        // Cannot delete if it has been converted to invoice or has returns
        long childrenCount = purchaseBillRepository.countByReferenceInvoiceIdAndDeletedFalse(id);
        if (childrenCount > 0) {
            return "redirect:/purchase/list?error=has_children";
        }

        // Reverse stock effects
        if ("INVOICE".equals(bill.getType())) {
            // Deactivate batches — syncStock will recalculate from remaining active batches
            batchRepository.findByPurchaseBillId(id).forEach(b -> {
                b.setActive(false);
                batchRepository.save(b);
                syncStock(b.getMedicine());
            });
            // Restore parent PO to PENDING so it can be re-converted or deleted
            if (bill.getReferenceInvoiceId() != null) {
                purchaseBillRepository.findById(bill.getReferenceInvoiceId()).ifPresent(po -> {
                    if ("PURCHASE_ORDER".equals(po.getType())) {
                        po.setStatus("PENDING");
                        purchaseBillRepository.save(po);
                    }
                });
            }
        } else if ("RETURN".equals(bill.getType())) {
            // Restore the batch quantities that were deducted by the return
            for (PurchaseBillItem item : bill.getItems()) {
                Medicine med = item.getMedicine();
                int qty = (item.getQuantity() != null ? item.getQuantity() : 0)
                        + (item.getFreeQuantity() != null ? item.getFreeQuantity() : 0);
                if (item.getBatchNumber() != null && !item.getBatchNumber().isBlank()) {
                    batchRepository.findByMedicineIdAndBatchNumber(med.getId(), item.getBatchNumber())
                            .ifPresent(b -> {
                                b.setQuantity((b.getQuantity() != null ? b.getQuantity() : 0) + qty);
                                b.setActive(true);
                                batchRepository.save(b);
                            });
                }
                syncStock(med);
            }
        }

        // Soft-delete only
        bill.setDeleted(true);
        purchaseBillRepository.save(bill);
        return "redirect:/purchase/list";
    }

    // ─── MARK PAID ────────────────────────────────────────────────────────────

    @PostMapping("/markPaid/{id}")
    public String markPaid(@PathVariable Long id,
            @RequestParam Double paidAmount,
            @RequestParam(required = false) String paymentMode,
            @RequestParam(required = false) String transactionRef) {
        PurchaseBill bill = purchaseBillRepository.findById(id).orElseThrow();
        bill.setPaidAmount((bill.getPaidAmount() != null ? bill.getPaidAmount() : 0) + paidAmount);
        double due = (bill.getNetAmount() != null ? bill.getNetAmount() : 0) - bill.getPaidAmount();
        bill.setDueAmount(due);
        if (paymentMode != null)
            bill.setPaymentMode(paymentMode);
        if (transactionRef != null)
            bill.setTransactionRef(transactionRef);
        bill.setStatus(due <= 0 ? "PAID" : "PARTIAL");
        purchaseBillRepository.save(bill);
        return "redirect:/purchase/list";
    }

    // ─── APIs ─────────────────────────────────────────────────────────────────

    @GetMapping("/api/medicine/search")
    @ResponseBody
    public List<Medicine> searchMedicines(@RequestParam String q) {
        if (q == null || q.isBlank())
            return medicineRepository.findByDeletedFalse();
        return medicineRepository.searchAll(q);
    }

    @PostMapping("/api/medicine/create")
    @ResponseBody
    public ResponseEntity<Medicine> createMedicine(@RequestBody Medicine medicine) {
        medicine.setDeleted(false);
        if (medicine.getCurrentStock() == null)
            medicine.setCurrentStock(0);
        return ResponseEntity.ok(medicineRepository.save(medicine));
    }

    @GetMapping("/api/medicine/{id}/batches")
    @ResponseBody
    public List<MedicineBatch> getBatches(@PathVariable Long id) {
        return batchRepository.findByMedicineIdOrderByExpiryDateAsc(id);
    }

    @GetMapping("/api/gstType")
    @ResponseBody
    public Map<String, String> resolveGstType(@RequestParam Long supplierId) {
        Supplier s = supplierRepository.findById(supplierId).orElse(null);
        String type = (s != null && s.getState() != null &&
                s.getState().trim().equalsIgnoreCase(companyState.trim())) ? "CGST_SGST" : "IGST";
        Map<String, String> r = new HashMap<>();
        r.put("gstType", type);
        r.put("companyState", companyState);
        r.put("supplierState", s != null && s.getState() != null ? s.getState() : "");
        return r;
    }

    // ─── HELPERS ─────────────────────────────────────────────────────────────

    private void populateFormModel(Model model, PurchaseBill bill) {
        model.addAttribute("bill", bill);
        model.addAttribute("suppliers", supplierRepository.findByDeletedFalseAndActiveTrue());
        model.addAttribute("medicines", medicineRepository.findByDeletedFalse());
        model.addAttribute("invoiceList", purchaseBillRepository.findByDeletedFalseAndType("INVOICE"));
        model.addAttribute("companyState", companyState);
        model.addAttribute("companyName", companyName);
    }

    private void autoNumber(PurchaseBill bill) {
        long ts = System.currentTimeMillis() % 1000000;
        switch (bill.getType()) {
            case "INVOICE" -> {
                if (bill.getInvoiceNumber() == null || bill.getInvoiceNumber().isBlank())
                    bill.setInvoiceNumber("PI-" + ts);
            }
            case "PURCHASE_ORDER" -> {
                if (bill.getPurchaseOrderNumber() == null || bill.getPurchaseOrderNumber().isBlank())
                    bill.setPurchaseOrderNumber("PO-" + ts);
            }
            case "CREDIT_NOTE" -> {
                if (bill.getSupplierInvoiceNumber() == null || bill.getSupplierInvoiceNumber().isBlank())
                    bill.setSupplierInvoiceNumber("CN-" + ts);
            }
            case "RETURN" -> {
                if (bill.getSupplierInvoiceNumber() == null || bill.getSupplierInvoiceNumber().isBlank())
                    bill.setSupplierInvoiceNumber("RET-" + ts);
            }
        }
    }

    private void deductStockForReturn(Medicine med, String batchNo, Integer qty, Integer freeQty) {
        int toDeduct = (qty != null ? qty : 0) + (freeQty != null ? freeQty : 0);
        if (toDeduct <= 0)
            return;
        if (batchNo != null && !batchNo.isBlank()) {
            batchRepository.findByMedicineIdAndBatchNumber(med.getId(), batchNo).ifPresent(b -> {
                int newQty = Math.max(0, b.totalStock() - toDeduct);
                b.setQuantity(newQty);
                b.setFreeQuantity(0);
                if (newQty == 0)
                    b.setActive(false);
                batchRepository.save(b);
            });
        }
        syncStock(med);
    }

    @SuppressWarnings("unchecked")
    private <T> T get(List<T> list, int index) {
        return (list != null && index < list.size()) ? list.get(index) : null;
    }

    private LocalDate parseDate(String s) {
        if (s == null || s.isBlank())
            return null;
        try {
            return LocalDate.parse(s);
        } catch (Exception e) {
            return null;
        }
    }

    private String typeLabel(String type) {
        return switch (type != null ? type : "") {
            case "INVOICE" -> "Tax Invoice";
            case "PURCHASE_ORDER" -> "Purchase Order";
            case "CREDIT_NOTE" -> "Credit Note";
            case "RETURN" -> "Return to Supplier";
            default -> "Purchase";
        };
    }

    /**
     * Syncs medicine.currentStock with the SUM of all active batch quantities.
     * This is the single source of truth — call after any batch
     * create/update/deactivate.
     */
    private void syncStock(Medicine med) {
        Integer batchTotal = batchRepository.sumStockByMedicineId(med.getId());
        med.setCurrentStock(batchTotal != null ? batchTotal : 0);
        medicineRepository.save(med);
    }
}
