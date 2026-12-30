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

@Service
@RequiredArgsConstructor
public class RequeueTicketUseCase {

    private final QueueTicketRepository ticketRepository;

    @Transactional
    public QueueTicket execute(UUID ticketId, String reason) {
        QueueTicket ticket = ticketRepository.findByIdForUpdate(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException(ReceptionErrorCode.TICKET_NOT_FOUND));
        if (!"MISSED".equals(ticket.getStatus())) {
            throw new ConflictException(ReceptionErrorCode.INVALID_TICKET_STATE);
        }
        ticket.setStatus("REQUEUED");
        ticket.setRequeueReason(reason == null ? "REQUEUED_BY_RECEPTION" : reason.trim());
        return ticketRepository.save(ticket);
    }
}
