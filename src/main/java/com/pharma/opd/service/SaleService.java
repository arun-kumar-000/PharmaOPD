package com.pharma.opd.service;

import com.pharma.opd.model.Sale;
import com.pharma.opd.model.SaleItem;
import com.pharma.opd.model.Medicine;
import com.pharma.opd.repository.SaleRepository;
import com.pharma.opd.repository.MedicineRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
public class SaleService {

    @Autowired
    private SaleRepository saleRepository;
    @Autowired
    private MedicineRepository medicineRepository;
    @Autowired
    private StockService stockService;

    @Transactional
    public Sale saveSale(Sale sale) {
        if (sale.getInvoiceNumber() == null || sale.getInvoiceNumber().isEmpty()) {
            sale.setInvoiceNumber("SL-" + System.currentTimeMillis() % 10000000);
        }
        if (sale.getSaleDate() == null) {
            sale.setSaleDate(LocalDateTime.now());
        }

        for (SaleItem item : sale.getItems()) {
            Medicine medicine = medicineRepository.findById(item.getMedicine().getId())
                    .orElseThrow(() -> new RuntimeException("Medicine not found"));

            if (medicine.getCurrentStock() < item.getQuantity()) {
                throw new RuntimeException("Insufficient stock for: " + medicine.getName());
            }

            // Snapshot data for the bill
            item.setMedicineName(medicine.getName());
            if (item.getBatchNumber() == null || item.getBatchNumber().isBlank()) {
                item.setBatchNumber(medicine.getBatchNumber());
            }
            item.setExpiryDate(medicine.getExpiryDate());
            item.setMrp(medicine.getMrp());
            if (item.getUnitRate() == null)
                item.setUnitRate(medicine.getSalePrice());
            if (item.getGstPercent() == null)
                item.setGstPercent(medicine.getGstPercentage());

            item.calculateAmounts(sale.getGstType());

            // Deduct stock using StockService
            stockService.deductStock(medicine, item.getQuantity(), item.getBatchNumber());
        }

        sale.calculateTotals();
        return saleRepository.save(sale);
    }

    @Transactional
    public void deleteSale(Long id) {
        Sale sale = saleRepository.findById(id).orElseThrow();
        // Restore stock
        for (SaleItem item : sale.getItems()) {
            Medicine med = item.getMedicine();
            if (med != null) {
                stockService.restoreStock(med, item.getQuantity(), item.getBatchNumber());
            }
        }
        sale.setDeleted(true);
        saleRepository.save(sale);
    }
}
