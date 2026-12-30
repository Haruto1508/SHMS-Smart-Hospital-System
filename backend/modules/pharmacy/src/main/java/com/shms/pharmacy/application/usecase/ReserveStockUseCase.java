package com.shms.pharmacy.application.usecase;

import com.shms.common.exception.ConflictException;
import com.shms.common.exception.ResourceNotFoundException;
import com.shms.pharmacy.application.util.BatchEligibilityUtils;
import com.shms.pharmacy.domain.exception.PharmacyErrorCode;
import com.shms.pharmacy.domain.model.MedicationBatch;
import com.shms.pharmacy.infrastructure.persistence.MedicationBatchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Reserves stock from a medication batch using pessimistic locking,
 * strictly blocking expired, recalled, or insufficient batches.
 */
@Service
@RequiredArgsConstructor
public class ReserveStockUseCase {

    private final MedicationBatchRepository batchRepository;

    @Transactional
    public MedicationBatch execute(UUID batchId, int qty) {
        MedicationBatch batch = batchRepository.findByIdForUpdate(batchId)
                .orElseThrow(() -> new ResourceNotFoundException(PharmacyErrorCode.BATCH_NOT_FOUND));

        if (batch.isRecalled()) {
            throw new ConflictException(PharmacyErrorCode.BATCH_RECALLED);
        }
        if (BatchEligibilityUtils.isExpired(batch, LocalDate.now())) {
            throw new ConflictException(PharmacyErrorCode.BATCH_EXPIRED);
        }
        if (qty <= 0 || batch.availableQty() < qty) {
            throw new ConflictException(PharmacyErrorCode.INSUFFICIENT_STOCK);
        }

        batch.setReservedQty(batch.getReservedQty() + qty);
        return batchRepository.save(batch);
    }
}
