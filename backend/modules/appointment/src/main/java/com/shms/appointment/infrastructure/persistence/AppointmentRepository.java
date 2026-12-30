package com.shms.appointment.infrastructure.persistence;

import com.shms.appointment.domain.model.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {
    Optional<Appointment> findByIdempotencyKey(String idempotencyKey);
}
