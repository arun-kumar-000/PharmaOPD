package com.pharma.opd.controller;

import com.pharma.opd.model.*;
import com.pharma.opd.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class ReportController {

    @Autowired
    private SaleRepository saleRepository;

    @Autowired
    private OpdEntryRepository opdEntryRepository;

    @Autowired
    private PurchaseBillRepository purchaseBillRepository;

    @Autowired
    private ExpenseRepository expenseRepository;

    @Autowired
    private MedicineBatchRepository medicineBatchRepository;

    @GetMapping("/reports")
    public String viewReports(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            Model model) {

        // Default to last 30 days if not set
        if (startDate == null) {
            startDate = LocalDate.now().minusDays(30);
        }
        if (endDate == null) {
            endDate = LocalDate.now();
        }

        LocalDateTime startLdt = startDate.atStartOfDay();
        LocalDateTime endLdt = endDate.atTime(LocalTime.MAX);

        // 1. Sales Report Calculations
        List<Sale> otcSalesList = saleRepository.findBySaleDateBetweenAndDeletedFalse(startLdt, endLdt);
        List<OpdEntry> opdSalesList = opdEntryRepository.findByVisitDateBetweenAndStatusNot(startLdt, endLdt,
                "CANCELLED");

        double totalOtcRevenue = 0.0;
        double totalOtcTax = 0.0;
        double otcCogs = 0.0;
        Map<String, Double> paymentModeTotals = new HashMap<>();

        for (Sale s : otcSalesList) {
            totalOtcRevenue += s.getNetAmount();
            totalOtcTax += s.getTotalGstAmount();
            paymentModeTotals.put(s.getPaymentMode(),
                    paymentModeTotals.getOrDefault(s.getPaymentMode(), 0.0) + s.getNetAmount());
            for (SaleItem item : s.getItems()) {
                double pp = (item.getMedicine() != null && item.getMedicine().getPurchasePrice() != null)
                        ? item.getMedicine().getPurchasePrice()
                        : (item.getUnitRate() * 0.7);
                otcCogs += (item.getQuantity() != null ? item.getQuantity() : 0) * pp;
            }
        }

        double totalOpdRevenue = 0.0;
        double totalConsultationFees = 0.0;
        double totalOpdMedicineRevenue = 0.0;
        double opdMedicineCogs = 0.0;

        for (OpdEntry opd : opdSalesList) {
            totalOpdRevenue += opd.getGrandTotal();
            totalConsultationFees += opd.getConsultationFees() != null ? opd.getConsultationFees() : 0.0;
            totalOpdMedicineRevenue += opd.getMedicineTotal() != null ? opd.getMedicineTotal() : 0.0;
            paymentModeTotals.put(opd.getPaymentMode(),
                    paymentModeTotals.getOrDefault(opd.getPaymentMode(), 0.0) + opd.getGrandTotal());
            for (OpdMedicineItem item : opd.getMedicines()) {
                double pp = (item.getMedicine() != null && item.getMedicine().getPurchasePrice() != null)
                        ? item.getMedicine().getPurchasePrice()
                        : (item.getUnitPrice() * 0.7);
                opdMedicineCogs += (item.getQuantity() != null ? item.getQuantity() : 0) * pp;
            }
        }

        double totalRevenue = totalOtcRevenue + totalOpdRevenue;

        // 2. Purchase Report Calculations
        List<PurchaseBill> purchaseList = purchaseBillRepository.findByPurchaseDateBetweenAndDeletedFalse(startDate,
                endDate);
        double totalPurchases = 0.0;
        double purchaseReturns = 0.0;
        for (PurchaseBill pb : purchaseList) {
            if ("RETURN".equalsIgnoreCase(pb.getType()) || "CREDIT_NOTE".equalsIgnoreCase(pb.getType())) {
                purchaseReturns += pb.getNetAmount();
            } else {
                totalPurchases += pb.getNetAmount();
            }
        }

        // 3. Expense Report Calculations
        List<Expense> expensesList = expenseRepository.findByExpenseDateBetween(startDate, endDate);
        double totalExpenses = 0.0;
        for (Expense exp : expensesList) {
            totalExpenses += exp.getAmount() != null ? exp.getAmount() : 0.0;
        }

        // 4. Profit & Loss calculations
        double totalSalesRevenue = totalOtcRevenue + totalOpdMedicineRevenue;
        double totalCOGS = otcCogs + opdMedicineCogs;
        double grossProfit = totalSalesRevenue - totalCOGS;
        double totalOperatingRevenue = grossProfit + totalConsultationFees;
        double netProfit = totalOperatingRevenue - totalExpenses;

        // 5. Expiry Alert Calculations
        // Fetch all active batches
        List<MedicineBatch> activeBatches = medicineBatchRepository.findByActiveTrue();
        List<Map<String, Object>> expiryAlerts = new ArrayList<>();
        LocalDate today = LocalDate.now();
        LocalDate warningLimit = today.plusDays(90);

        for (MedicineBatch b : activeBatches) {
            if (b.totalStock() <= 0)
                continue;

            LocalDate expDate = b.getExpiryDate();
            if (expDate != null) {
                Map<String, Object> alert = new HashMap<>();
                alert.put("medicineName", b.getMedicine() != null ? b.getMedicine().getName() : "Unknown");
                alert.put("batchNumber", b.getBatchNumber());
                alert.put("expiryDate", expDate);
                alert.put("stock", b.totalStock());

                if (expDate.isBefore(today)) {
                    alert.put("status", "EXPIRED");
                    alert.put("class", "table-danger text-danger");
                    expiryAlerts.add(alert);
                } else if (expDate.isBefore(warningLimit)) {
                    alert.put("status", "EXPIRING SOON");
                    alert.put("class", "table-warning text-warning-dark");
                    expiryAlerts.add(alert);
                }
            }
        }

        // Add to model
        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);

        // Sales metrics
        model.addAttribute("otcSalesCount", otcSalesList.size());
        model.addAttribute("opdSalesCount", opdSalesList.size());
        model.addAttribute("totalOtcRevenue", totalOtcRevenue);
        model.addAttribute("totalOpdRevenue", totalOpdRevenue);
        model.addAttribute("totalRevenue", totalRevenue);
        model.addAttribute("totalOtcTax", totalOtcTax);
        model.addAttribute("totalConsultationFees", totalConsultationFees);
        model.addAttribute("totalOpdMedicineRevenue", totalOpdMedicineRevenue);
        model.addAttribute("paymentModeTotals", paymentModeTotals);
        model.addAttribute("otcSalesList", otcSalesList);
        model.addAttribute("opdSalesList", opdSalesList);

        // Purchases metrics
        model.addAttribute("totalPurchases", totalPurchases);
        model.addAttribute("purchaseReturns", purchaseReturns);
        model.addAttribute("purchaseList", purchaseList);

        // Expense metrics
        model.addAttribute("totalExpenses", totalExpenses);
        model.addAttribute("expensesList", expensesList);

        // Profit & Loss metrics
        model.addAttribute("totalSalesRevenue", totalSalesRevenue);
        model.addAttribute("totalCOGS", totalCOGS);
        model.addAttribute("grossProfit", grossProfit);
        model.addAttribute("totalOperatingRevenue", totalOperatingRevenue);
        model.addAttribute("netProfit", netProfit);

        // Expiry list
        model.addAttribute("expiryAlerts", expiryAlerts);

        return "reports";
    }
}
