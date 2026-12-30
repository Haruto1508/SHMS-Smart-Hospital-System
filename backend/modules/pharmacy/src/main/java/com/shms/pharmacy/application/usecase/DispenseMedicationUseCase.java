package com.shms.pharmacy.application.usecase;

import com.shms.common.exception.ConflictException;
import com.shms.common.exception.ResourceNotFoundException;
import com.shms.pharmacy.application.util.BatchEligibilityUtils;
import com.shms.pharmacy.domain.exception.PharmacyErrorCode;
import com.shms.pharmacy.domain.model.DispenseRecord;
import com.shms.pharmacy.domain.model.MedicationBatch;
import com.shms.pharmacy.infrastructure.persistence.DispenseRecordRepository;
import com.shms.pharmacy.infrastructure.persistence.MedicationBatchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

/**
 * Atomically dispenses medication from a reserved batch with idempotency protection.
 */
@Service
@RequiredArgsConstructor
public class DispenseMedicationUseCase {

    private final MedicationBatchRepository batchRepository;
    private final DispenseRecordRepository dispenseRepository;

    @Transactional
    public DispenseRecord execute(UUID batchId, UUID prescriptionId, int qty,
                                  UUID pharmacistId, String idempotencyKey, boolean partial) {
        Optional<DispenseRecord> existing = dispenseRepository.findByIdempotencyKey(idempotencyKey);
        if (existing.isPresent()) {
            return existing.get();
        }

        MedicationBatch batch = batchRepository.findByIdForUpdate(batchId)
                .orElseThrow(() -> new ResourceNotFoundException(PharmacyErrorCode.BATCH_NOT_FOUND));

        if (batch.isRecalled()) {
            throw new ConflictException(PharmacyErrorCode.BATCH_RECALLED);
        }
        if (BatchEligibilityUtils.isExpired(batch, LocalDate.now())) {
            throw new ConflictException(PharmacyErrorCode.BATCH_EXPIRED);
        }
        if (qty <= 0 || batch.getOnHandQty() < qty) {
            throw new ConflictException(PharmacyErrorCode.INSUFFICIENT_STOCK);
        }

        batch.setOnHandQty(batch.getOnHandQty() - qty);
        batch.setReservedQty(Math.max(0, batch.getReservedQty() - qty));
        batchRepository.save(batch);

        return dispenseRepository.save(DispenseRecord.builder()
                .id(UUID.randomUUID())
                .prescriptionId(prescriptionId)
                .idempotencyKey(idempotencyKey)
                .pharmacistId(pharmacistId)
                .status(partial ? "PARTIALLY_DISPENSED" : "DISPENSED")
                .dispensedAt(Instant.now())
                .build());
    }
}
