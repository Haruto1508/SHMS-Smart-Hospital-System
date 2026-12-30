package com.shms.reception.application.usecase;

import com.shms.common.response.PageResponse;
import com.shms.common.util.PaginationUtils;
import com.shms.reception.domain.model.QueueTicket;
import com.shms.reception.infrastructure.persistence.QueueTicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Lists queue tickets for staff management views with server-side pagination.
 */
@Service
@RequiredArgsConstructor
public class ListQueueTicketsUseCase {

    private final QueueTicketRepository ticketRepository;

    @Transactional(readOnly = true)
    public PageResponse<QueueTicket> execute(UUID departmentId, Pageable pageable) {
        if (departmentId == null) {
            return PaginationUtils.fromPage(ticketRepository.findAll(pageable), q -> q);
        }
        return PaginationUtils.fromPage(
                ticketRepository.findByDepartmentIdOrderByPriorityDescCreatedAtAsc(departmentId, pageable),
                q -> q);
    }
}
