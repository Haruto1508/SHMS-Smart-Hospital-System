package com.shms.reception.application.usecase;

import com.shms.common.exception.ConflictException;
import com.shms.common.exception.ResourceNotFoundException;
import com.shms.reception.domain.exception.ReceptionErrorCode;
import com.shms.reception.domain.model.QueueTicket;
import com.shms.reception.infrastructure.persistence.QueueTicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Marks a CALLED queue ticket as MISSED and increments {@code missedCount}.
 */
@Service
@RequiredArgsConstructor
public class MarkQueueMissedUseCase {

    private final QueueTicketRepository ticketRepository;

    @Transactional
    public QueueTicket execute(UUID ticketId) {
        QueueTicket ticket = ticketRepository.findByIdForUpdate(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException(ReceptionErrorCode.TICKET_NOT_FOUND));

        if (!"CALLED".equals(ticket.getStatus())) {
            throw new ConflictException(ReceptionErrorCode.INVALID_TICKET_STATE);
        }

        ticket.setStatus("MISSED");
        ticket.setMissedCount(ticket.getMissedCount() + 1);
        return ticketRepository.save(ticket);
    }
}
