package com.shms.appointment.application.usecase;

import com.shms.appointment.application.util.AppointmentCodeUtils;
import com.shms.appointment.domain.exception.AppointmentErrorCode;
import com.shms.appointment.domain.model.Appointment;
import com.shms.appointment.domain.model.AppointmentSlot;
import com.shms.appointment.domain.model.SlotHold;
import com.shms.appointment.infrastructure.persistence.AppointmentRepository;
import com.shms.appointment.infrastructure.persistence.AppointmentSlotRepository;
import com.shms.appointment.infrastructure.persistence.SlotHoldRepository;
import com.shms.appointment.presentation.request.ConfirmAppointmentRequest;
import com.shms.common.exception.ConflictException;
import com.shms.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/**
 * Converts an active {@link SlotHold} into a confirmed {@link Appointment} atomically.
 * Locks the hold and slot rows to guard against races with the expiration job.
 */
@Service
@RequiredArgsConstructor
public class ConfirmAppointmentUseCase {

    private final SlotHoldRepository holdRepository;
    private final AppointmentSlotRepository slotRepository;
    private final AppointmentRepository appointmentRepository;

    @Transactional
    public Appointment execute(ConfirmAppointmentRequest request, String idempotencyKey) {
        Optional<Appointment> existing = appointmentRepository.findByIdempotencyKey(idempotencyKey);
        if (existing.isPresent()) {
            return existing.get();
        }

        SlotHold hold = holdRepository.findByIdForUpdate(request.getHoldId())
                .orElseThrow(() -> new ResourceNotFoundException(AppointmentErrorCode.HOLD_NOT_FOUND));

        Instant now = Instant.now();
        if (!"HELD".equals(hold.getStatus()) || !hold.getExpiresAt().isAfter(now)) {
            throw new ConflictException(AppointmentErrorCode.HOLD_EXPIRED);
        }

        AppointmentSlot slot = slotRepository.findByIdForUpdate(hold.getSlotId())
                .orElseThrow(() -> new ResourceNotFoundException(AppointmentErrorCode.SLOT_NOT_FOUND));

        hold.setStatus("CONFIRMED");
        holdRepository.save(hold);

        slot.setHeldCount(Math.max(0, slot.getHeldCount() - 1));
        slot.setBookedCount(slot.getBookedCount() + 1);
        slotRepository.save(slot);

        Appointment appointment = Appointment.builder()
                .id(UUID.randomUUID())
                .bookingCode(AppointmentCodeUtils.generateBookingCode(now))
                .qrToken(AppointmentCodeUtils.generateOpaqueQrToken())
                .slotId(slot.getId())
                .patientId(hold.getPatientId())
                .doctorId(slot.getDoctorId())
                .departmentId(slot.getDepartmentId())
                .serviceId(slot.getServiceId())
                .reasonForVisit(request.getReasonForVisit())
                .status("CONFIRMED")
                .idempotencyKey(idempotencyKey)
                .createdAt(now)
                .updatedAt(now)
                .build();

        return appointmentRepository.save(appointment);
    }
}
