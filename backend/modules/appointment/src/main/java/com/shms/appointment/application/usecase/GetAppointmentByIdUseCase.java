package com.shms.appointment.application.usecase;

import com.shms.appointment.domain.exception.AppointmentErrorCode;
import com.shms.appointment.domain.model.Appointment;
import com.shms.appointment.infrastructure.persistence.AppointmentRepository;
import com.shms.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GetAppointmentByIdUseCase {

    private final AppointmentRepository appointmentRepository;

    @Transactional(readOnly = true)
    public Appointment execute(UUID appointmentId) {
        return appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException(AppointmentErrorCode.APPOINTMENT_NOT_FOUND));
    }
}
