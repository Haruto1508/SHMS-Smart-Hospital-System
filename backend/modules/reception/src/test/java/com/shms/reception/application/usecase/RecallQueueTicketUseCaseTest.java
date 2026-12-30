package com.shms.reception.application.usecase;

import com.shms.common.exception.ConflictException;
import com.shms.reception.domain.model.QueueTicket;
import com.shms.reception.infrastructure.persistence.QueueTicketRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RecallQueueTicketUseCaseTest {

    @Mock
    private QueueTicketRepository ticketRepository;

    @InjectMocks
    private RecallQueueTicketUseCase useCase;

    @Test
    void execute_shouldThrowConflictWhenRecallLimitExceeded() {
        ReflectionTestUtils.setField(useCase, "recallLimit", 3);
        UUID ticketId = UUID.randomUUID();
        QueueTicket ticket = QueueTicket.builder()
                .id(ticketId)
                .status("MISSED")
                .missedCount(3)
                .build();

        when(ticketRepository.findByIdForUpdate(ticketId)).thenReturn(Optional.of(ticket));
        assertThrows(ConflictException.class, () -> useCase.execute(ticketId));
    }
}
