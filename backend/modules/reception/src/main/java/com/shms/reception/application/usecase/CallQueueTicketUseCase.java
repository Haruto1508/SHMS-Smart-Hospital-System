package com.shms.reception.application.usecase;

import com.shms.common.exception.ConflictException;
import com.shms.common.exception.ResourceNotFoundException;
import com.shms.reception.domain.exception.ReceptionErrorCode;
import com.shms.reception.domain.model.QueueTicket;
import com.shms.reception.infrastructure.persistence.QueueTicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

/**
 * Atomically calls a WAITING or REQUEUED ticket so only one staff member succeeds.
 */
@Service
@RequiredArgsConstructor
public class CallQueueTicketUseCase {

    private final QueueTicketRepository ticketRepository;

    @Transactional
    public QueueTicket execute(UUID ticketId, UUID staffId) {
        QueueTicket ticket = ticketRepository.findByIdForUpdate(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException(ReceptionErrorCode.TICKET_NOT_FOUND));

        if (!"WAITING".equals(ticket.getStatus()) && !"REQUEUED".equals(ticket.getStatus())) {
            throw new ConflictException(ReceptionErrorCode.INVALID_TICKET_STATE);
        }

        ticket.setStatus("CALLED");
        ticket.setAssignedStaffId(staffId);
        ticket.setCalledAt(Instant.now());
        return ticketRepository.save(ticket);
    }
}
