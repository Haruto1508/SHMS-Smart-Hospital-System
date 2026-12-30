package com.shms.scheduling.application.usecase;

import com.shms.common.exception.ConflictException;
import com.shms.scheduling.domain.model.WorkingShift;
import com.shms.scheduling.infrastructure.persistence.WorkingShiftRepository;
import com.shms.scheduling.presentation.request.CreateShiftRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link CreateShiftUseCase}.
 */
@ExtendWith(MockitoExtension.class)
class CreateShiftUseCaseTest {

    @Mock
    private WorkingShiftRepository shiftRepository;

    @InjectMocks
    private CreateShiftUseCase useCase;

    @Test
    void execute_shouldCreateDraftShiftWhenNoOverlapExists() {
        CreateShiftRequest request = buildRequest(LocalTime.of(8, 0), LocalTime.of(12, 0));
        when(shiftRepository.findByRoomIdAndShiftDateAndStatusNot(any(), any(), any()))
                .thenReturn(List.of());
        when(shiftRepository.save(any(WorkingShift.class))).thenAnswer(inv -> inv.getArgument(0));

        WorkingShift shift = useCase.execute(request);
        assertEquals("DRAFT", shift.getStatus());
    }

    @Test
    void execute_shouldThrowConflictWhenRoomAlreadyBooked() {
        CreateShiftRequest request = buildRequest(LocalTime.of(9, 0), LocalTime.of(13, 0));
        WorkingShift existing = WorkingShift.builder()
                .startTime(LocalTime.of(8, 0))
                .endTime(LocalTime.of(12, 0))
                .build();

        when(shiftRepository.findByRoomIdAndShiftDateAndStatusNot(any(), any(), any()))
                .thenReturn(List.of(existing));

        assertThrows(ConflictException.class, () -> useCase.execute(request));
    }

    private CreateShiftRequest buildRequest(LocalTime start, LocalTime end) {
        CreateShiftRequest req = new CreateShiftRequest();
        req.setDepartmentId(UUID.randomUUID());
        req.setRoomId(UUID.randomUUID());
        req.setShiftDate(LocalDate.of(2026, 12, 30));
        req.setStartTime(start);
        req.setEndTime(end);
        return req;
    }
}
