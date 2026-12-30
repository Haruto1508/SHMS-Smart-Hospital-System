package com.shms.notification.application.usecase;

import com.shms.notification.domain.model.MedicationReminder;
import com.shms.notification.infrastructure.persistence.MedicationReminderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

/**
 * Schedules a medication reminder for a dispensed prescription item.
 */
@Service
@RequiredArgsConstructor
public class ScheduleMedicationReminderUseCase {

    private final MedicationReminderRepository reminderRepository;

    @Transactional
    public MedicationReminder execute(UUID patientId, UUID prescriptionId, String medicationName, Instant scheduledAt) {
        return reminderRepository.save(MedicationReminder.builder()
                .id(UUID.randomUUID())
                .patientId(patientId)
                .prescriptionId(prescriptionId)
                .medicationName(medicationName.trim())
                .scheduledAt(scheduledAt)
                .status("SCHEDULED")
                .createdAt(Instant.now())
                .build());
    }
}
