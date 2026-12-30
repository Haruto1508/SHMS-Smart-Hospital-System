package com.shms.reception.application.usecase;

import com.shms.common.exception.ConflictException;
import com.shms.common.exception.ResourceNotFoundException;
import com.shms.reception.domain.exception.ReceptionErrorCode;
import com.shms.reception.domain.model.QueueTicket;
import com.shms.reception.infrastructure.persistence.QueueTicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

/**
 * Recalls a MISSED queue ticket if the recall limit has not been reached.
 */
@Service
@RequiredArgsConstructor
public class RecallQueueTicketUseCase {

    private final QueueTicketRepository ticketRepository;

    @Value("${shms.queue.recall-limit:3}")
    private int recallLimit;

    @Transactional
    public QueueTicket execute(UUID ticketId) {
        QueueTicket ticket = ticketRepository.findByIdForUpdate(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException(ReceptionErrorCode.TICKET_NOT_FOUND));

        if (!"MISSED".equals(ticket.getStatus())) {
            throw new ConflictException(ReceptionErrorCode.INVALID_TICKET_STATE);
        }
        if (ticket.getMissedCount() >= recallLimit) {
            throw new ConflictException(ReceptionErrorCode.RECALL_LIMIT_EXCEEDED);
        }

        ticket.setStatus("CALLED");
        ticket.setCalledAt(Instant.now());
        return ticketRepository.save(ticket);
    }
}
