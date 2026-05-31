package com.pharma.opd.service;

import com.pharma.opd.model.Sale;
import com.pharma.opd.model.SaleItem;
import com.pharma.opd.model.Medicine;
import com.pharma.opd.repository.SaleRepository;
import com.pharma.opd.repository.MedicineRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@Service
public class SaleService {

    @Autowired
    private SaleRepository saleRepository;
    @Autowired
    private MedicineRepository medicineRepository;

    @Transactional
    public Sale saveSale(Sale sale) {
        if (sale.getInvoiceNumber() == null) {
            sale.setInvoiceNumber("INV-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }

        for (SaleItem item : sale.getItems()) {
            Medicine medicine = medicineRepository.findById(item.getMedicine().getId())
                    .orElseThrow(() -> new RuntimeException("Medicine not found"));

            if (medicine.getCurrentStock() < item.getQuantity()) {
                throw new RuntimeException("Insufficient stock for: " + medicine.getName());
            }

            medicine.setCurrentStock(medicine.getCurrentStock() - item.getQuantity());
            medicineRepository.save(medicine);
        }

        return saleRepository.save(sale);
    }
}
