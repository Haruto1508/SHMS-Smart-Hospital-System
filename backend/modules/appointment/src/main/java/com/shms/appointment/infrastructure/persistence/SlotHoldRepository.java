package com.shms.appointment.infrastructure.persistence;

import com.shms.appointment.domain.model.SlotHold;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SlotHoldRepository extends JpaRepository<SlotHold, UUID> {

    Optional<SlotHold> findByIdempotencyKey(String idempotencyKey);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT h FROM SlotHold h WHERE h.id = :id")
    Optional<SlotHold> findByIdForUpdate(@Param("id") UUID id);

    List<SlotHold> findByStatusAndExpiresAtBefore(String status, Instant now);
}
