package com.shms.reception.infrastructure.persistence;

import com.shms.reception.domain.model.CheckInRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CheckInRecordRepository extends JpaRepository<CheckInRecord, UUID> {
    Optional<CheckInRecord> findByIdempotencyKey(String idempotencyKey);
    boolean existsByAppointmentId(UUID appointmentId);
}
