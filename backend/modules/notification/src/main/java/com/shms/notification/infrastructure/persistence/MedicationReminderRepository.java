package com.shms.notification.infrastructure.persistence;

import com.shms.notification.domain.model.MedicationReminder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface MedicationReminderRepository extends JpaRepository<MedicationReminder, UUID> {
    Page<MedicationReminder> findByPatientIdOrderByScheduledAtAsc(UUID patientId, Pageable pageable);
}
