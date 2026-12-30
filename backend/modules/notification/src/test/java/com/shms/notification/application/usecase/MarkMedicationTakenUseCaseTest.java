package com.shms.notification.application.usecase;

import com.shms.common.exception.ConflictException;
import com.shms.notification.domain.model.MedicationReminder;
import com.shms.notification.infrastructure.persistence.MedicationReminderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MarkMedicationTakenUseCaseTest {

    @Mock
    private MedicationReminderRepository reminderRepository;

    @InjectMocks
    private MarkMedicationTakenUseCase useCase;

    @Test
    void execute_shouldRejectAlreadyTakenReminder() {
        UUID id = UUID.randomUUID();
        MedicationReminder taken = MedicationReminder.builder().id(id).status("TAKEN").build();
        when(reminderRepository.findById(id)).thenReturn(Optional.of(taken));
        assertThrows(ConflictException.class, () -> useCase.execute(id));
    }
}
