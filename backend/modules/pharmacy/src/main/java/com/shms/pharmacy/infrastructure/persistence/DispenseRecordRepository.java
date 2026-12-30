package com.shms.pharmacy.infrastructure.persistence;

import com.shms.pharmacy.domain.model.DispenseRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface DispenseRecordRepository extends JpaRepository<DispenseRecord, UUID> {
    Optional<DispenseRecord> findByIdempotencyKey(String idempotencyKey);
}
