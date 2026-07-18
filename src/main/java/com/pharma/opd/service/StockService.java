package com.pharma.opd.service;

import com.pharma.opd.model.Medicine;
import com.pharma.opd.model.MedicineBatch;
import com.pharma.opd.repository.MedicineBatchRepository;
import com.pharma.opd.repository.MedicineRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StockService {

    @Autowired
    private MedicineRepository medicineRepository;

    @Autowired
    private MedicineBatchRepository batchRepository;

    @Transactional
    public void syncStock(Medicine med) {
        Integer totalStock = batchRepository.sumStockByMedicineId(med.getId());
        med.setCurrentStock(totalStock != null ? totalStock : 0);
        medicineRepository.save(med);
    }

    @Transactional
    public void deductStock(Medicine medicine, int quantityToDeduct, String preferredBatch) {
        if (quantityToDeduct <= 0)
            return;

        int remaining = quantityToDeduct;

        // 1. Try preferred batch first if specified
        if (preferredBatch != null && !preferredBatch.isBlank()) {
            MedicineBatch batch = batchRepository.findByMedicineIdAndBatchNumber(medicine.getId(), preferredBatch)
                    .orElse(null);
            if (batch != null && batch.isActive()) {
                int currentQty = batch.getQuantity() != null ? batch.getQuantity() : 0;
                if (currentQty > 0) {
                    int take = Math.min(currentQty, remaining);
                    batch.setQuantity(currentQty - take);
                    batchRepository.save(batch);
                    remaining -= take;
                }
            }
        }

        // 2. FIFO from active batches if remaining > 0
        if (remaining > 0) {
            List<MedicineBatch> activeBatches = batchRepository.findActiveBatchesByMedicineId(medicine.getId());
            for (MedicineBatch batch : activeBatches) {
                if (preferredBatch != null && preferredBatch.equals(batch.getBatchNumber())) {
                    continue; // already handled above
                }
                int currentQty = batch.getQuantity() != null ? batch.getQuantity() : 0;
                if (currentQty > 0) {
                    int take = Math.min(currentQty, remaining);
                    batch.setQuantity(currentQty - take);
                    batchRepository.save(batch);
                    remaining -= take;
                    if (remaining <= 0)
                        break;
                }
            }
        }

        // 3. Fallback: if remaining > 0, deduct from the first active batch or default
        // batch (allowing negative stock)
        if (remaining > 0) {
            List<MedicineBatch> activeBatches = batchRepository.findActiveBatchesByMedicineId(medicine.getId());
            if (!activeBatches.isEmpty()) {
                MedicineBatch batch = activeBatches.get(0);
                int currentQty = batch.getQuantity() != null ? batch.getQuantity() : 0;
                batch.setQuantity(currentQty - remaining);
                batchRepository.save(batch);
            } else {
                String batchNo = preferredBatch != null && !preferredBatch.isBlank() ? preferredBatch : "DEFAULT";
                MedicineBatch defaultBatch = batchRepository.findByMedicineIdAndBatchNumber(medicine.getId(), batchNo)
                        .orElse(null);
                if (defaultBatch == null) {
                    defaultBatch = new MedicineBatch();
                    defaultBatch.setMedicine(medicine);
                    defaultBatch.setBatchNumber(batchNo);
                    defaultBatch.setActive(true);
                }
                int currentQty = defaultBatch.getQuantity() != null ? defaultBatch.getQuantity() : 0;
                defaultBatch.setQuantity(currentQty - remaining);
                batchRepository.save(defaultBatch);
            }
        }

        syncStock(medicine);
    }

    @Transactional
    public void restoreStock(Medicine medicine, int quantityToRestore, String preferredBatch) {
        if (quantityToRestore <= 0)
            return;

        String batchNo = preferredBatch != null && !preferredBatch.isBlank() ? preferredBatch : null;

        MedicineBatch batch = null;
        if (batchNo != null) {
            batch = batchRepository.findByMedicineIdAndBatchNumber(medicine.getId(), batchNo).orElse(null);
        }

        if (batch == null) {
            List<MedicineBatch> activeBatches = batchRepository.findActiveBatchesByMedicineId(medicine.getId());
            if (!activeBatches.isEmpty()) {
                batch = activeBatches.get(0);
            }
        }

        if (batch == null) {
            batch = new MedicineBatch();
            batch.setMedicine(medicine);
            batch.setBatchNumber(batchNo != null ? batchNo : "RESTORED");
            batch.setActive(true);
        }

        int currentQty = batch.getQuantity() != null ? batch.getQuantity() : 0;
        batch.setQuantity(currentQty + quantityToRestore);
        batchRepository.save(batch);

        syncStock(medicine);
    }
}
