package com.shms.appointment.application.usecase;

import com.shms.appointment.domain.exception.AppointmentErrorCode;
import com.shms.appointment.domain.model.AppointmentSlot;
import com.shms.appointment.domain.model.SlotHold;
import com.shms.appointment.infrastructure.persistence.AppointmentSlotRepository;
import com.shms.appointment.infrastructure.persistence.SlotHoldRepository;
import com.shms.appointment.presentation.request.HoldSlotRequest;
import com.shms.common.exception.BaseBusinessException;
import com.shms.common.exception.ConflictException;
import com.shms.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/**
 * Atomically places a temporary hold on an appointment slot using pessimistic locking
 * and idempotency to prevent overbooking under concurrent requests.
 */
@Service
@RequiredArgsConstructor
public class HoldSlotUseCase {

    private final AppointmentSlotRepository slotRepository;
    private final SlotHoldRepository holdRepository;

    @Value("${shms.appointment.slot-hold-minutes:5}")
    private long holdMinutes;

    @Transactional
    public SlotHold execute(HoldSlotRequest request, String idempotencyKey) {
        Optional<SlotHold> existing = holdRepository.findByIdempotencyKey(idempotencyKey);
        if (existing.isPresent()) {
            return existing.get();
        }

        AppointmentSlot slot = slotRepository.findByIdForUpdate(request.getSlotId())
                .orElseThrow(() -> new ResourceNotFoundException(AppointmentErrorCode.SLOT_NOT_FOUND));

        Instant now = Instant.now();
        if (!slot.getStartAt().isAfter(now)) {
            throw new BaseBusinessException(AppointmentErrorCode.SLOT_IN_PAST);
        }
        if (slot.availableCapacity() <= 0) {
            throw new ConflictException(AppointmentErrorCode.SLOT_FULL);
        }

        slot.setHeldCount(slot.getHeldCount() + 1);
        slotRepository.save(slot);

        SlotHold hold = SlotHold.builder()
                .id(UUID.randomUUID())
                .slotId(slot.getId())
                .patientId(request.getPatientId())
                .idempotencyKey(idempotencyKey)
                .expiresAt(now.plus(Duration.ofMinutes(holdMinutes)))
                .status("HELD")
                .createdAt(now)
                .build();

        return holdRepository.save(hold);
    }
}
