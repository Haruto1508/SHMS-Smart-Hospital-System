package com.shms.appointment.application.usecase;

import com.shms.appointment.domain.exception.AppointmentErrorCode;
import com.shms.appointment.domain.model.Appointment;
import com.shms.appointment.domain.model.AppointmentSlot;
import com.shms.appointment.infrastructure.persistence.AppointmentRepository;
import com.shms.appointment.infrastructure.persistence.AppointmentSlotRepository;
import com.shms.appointment.presentation.request.CancelAppointmentRequest;
import com.shms.common.exception.ConflictException;
import com.shms.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

/**
 * Cancels a confirmed appointment and atomically releases the reserved slot capacity.
 */
@Service
@RequiredArgsConstructor
public class CancelAppointmentUseCase {

    private final AppointmentRepository appointmentRepository;
    private final AppointmentSlotRepository slotRepository;

    @Transactional
    public Appointment execute(UUID appointmentId, CancelAppointmentRequest request) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException(AppointmentErrorCode.APPOINTMENT_NOT_FOUND));

        if (!"CONFIRMED".equals(appointment.getStatus())) {
            throw new ConflictException(AppointmentErrorCode.INVALID_STATE);
        }

        AppointmentSlot slot = slotRepository.findByIdForUpdate(appointment.getSlotId())
                .orElseThrow(() -> new ResourceNotFoundException(AppointmentErrorCode.SLOT_NOT_FOUND));

        slot.setBookedCount(Math.max(0, slot.getBookedCount() - 1));
        slotRepository.save(slot);

        appointment.setStatus("CANCELLED");
        appointment.setCancellationReason(request.getReason().trim());
        appointment.setUpdatedAt(Instant.now());
        return appointmentRepository.save(appointment);
    }
}
