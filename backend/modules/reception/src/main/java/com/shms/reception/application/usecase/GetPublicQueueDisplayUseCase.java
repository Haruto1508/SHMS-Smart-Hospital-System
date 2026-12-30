package com.shms.reception.application.usecase;

import com.shms.common.response.PageResponse;
import com.shms.common.util.PaginationUtils;
import com.shms.reception.infrastructure.persistence.QueueTicketRepository;
import com.shms.reception.presentation.response.PublicQueueDisplayItem;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Returns privacy-safe queue entries for public waiting-room screens.
 */
@Service
@RequiredArgsConstructor
public class GetPublicQueueDisplayUseCase {

    private static final List<String> VISIBLE_STATUSES = List.of("WAITING", "CALLED", "IN_SERVICE", "REQUEUED");

    private final QueueTicketRepository ticketRepository;

    @Transactional(readOnly = true)
    public PageResponse<PublicQueueDisplayItem> execute(UUID departmentId, Pageable pageable) {
        return PaginationUtils.fromPage(
                ticketRepository.findByDepartmentIdAndStatusInOrderByPriorityDescCreatedAtAsc(
                        departmentId, VISIBLE_STATUSES, pageable),
                PublicQueueDisplayItem::from);
    }
}
