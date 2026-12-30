package com.shms.pharmacy.infrastructure.persistence;

import com.shms.pharmacy.domain.model.MedicationBatch;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface MedicationBatchRepository extends JpaRepository<MedicationBatch, UUID> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM MedicationBatch b WHERE b.id = :id")
    Optional<MedicationBatch> findByIdForUpdate(@Param("id") UUID id);
}
