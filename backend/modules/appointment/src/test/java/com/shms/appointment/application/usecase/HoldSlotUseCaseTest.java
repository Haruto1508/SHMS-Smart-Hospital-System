package com.shms.appointment.application.usecase;

import com.shms.appointment.domain.model.AppointmentSlot;
import com.shms.appointment.infrastructure.persistence.AppointmentSlotRepository;
import com.shms.appointment.infrastructure.persistence.SlotHoldRepository;
import com.shms.appointment.presentation.request.HoldSlotRequest;
import com.shms.common.exception.ConflictException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HoldSlotUseCaseTest {

    @Mock
    private AppointmentSlotRepository slotRepository;

    @Mock
    private SlotHoldRepository holdRepository;

    @InjectMocks
    private HoldSlotUseCase useCase;

    @Test
    void execute_shouldThrowConflictWhenSlotIsFull() {
        UUID slotId = UUID.randomUUID();
        HoldSlotRequest request = new HoldSlotRequest();
        request.setSlotId(slotId);
        request.setPatientId(UUID.randomUUID());

        AppointmentSlot fullSlot = AppointmentSlot.builder()
                .id(slotId)
                .startAt(Instant.now().plus(Duration.ofHours(2)))
                .totalCapacity(1)
                .bookedCount(1)
                .heldCount(0)
                .build();

        when(holdRepository.findByIdempotencyKey("idem-1")).thenReturn(Optional.empty());
        when(slotRepository.findByIdForUpdate(slotId)).thenReturn(Optional.of(fullSlot));

        assertThrows(ConflictException.class, () -> useCase.execute(request, "idem-1"));
    }
}
