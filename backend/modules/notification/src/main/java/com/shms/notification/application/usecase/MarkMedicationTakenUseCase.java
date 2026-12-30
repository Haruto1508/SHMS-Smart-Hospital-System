package com.shms.notification.application.usecase;

import com.shms.common.exception.ConflictException;
import com.shms.common.exception.ResourceNotFoundException;
import com.shms.notification.domain.exception.NotificationErrorCode;
import com.shms.notification.domain.model.MedicationReminder;
import com.shms.notification.infrastructure.persistence.MedicationReminderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

/**
 * Marks a scheduled medication reminder as taken by the patient.
 */
@Service
@RequiredArgsConstructor
public class MarkMedicationTakenUseCase {

    private final MedicationReminderRepository reminderRepository;

    @Transactional
    public MedicationReminder execute(UUID reminderId) {
        MedicationReminder reminder = reminderRepository.findById(reminderId)
                .orElseThrow(() -> new ResourceNotFoundException(NotificationErrorCode.NOT_FOUND));
        if (!"SCHEDULED".equals(reminder.getStatus())) {
            throw new ConflictException(NotificationErrorCode.INVALID_STATE);
        }
        reminder.setStatus("TAKEN");
        reminder.setTakenAt(Instant.now());
        return reminderRepository.save(reminder);
    }
}
