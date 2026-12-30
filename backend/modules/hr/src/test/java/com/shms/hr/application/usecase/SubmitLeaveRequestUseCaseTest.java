package com.shms.hr.application.usecase;

import com.shms.common.exception.BaseBusinessException;
import com.shms.hr.infrastructure.persistence.LeaveRequestRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class SubmitLeaveRequestUseCaseTest {

    @Mock
    private LeaveRequestRepository leaveRepository;

    @InjectMocks
    private SubmitLeaveRequestUseCase useCase;

    @Test
    void execute_shouldRejectEndDateBeforeStartDate() {
        assertThrows(BaseBusinessException.class, () -> useCase.execute(
                UUID.randomUUID(), LocalDate.of(2026, 12, 30), LocalDate.of(2026, 12, 29), "Vacation"));
    }
}
