package com.shms.reception.presentation.response;

import com.shms.reception.domain.model.QueueTicket;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

/**
 * Privacy-safe DTO for public queue display boards.
 * Intentionally omits patient names, diagnoses, and any sensitive PII.
 */
@Getter
@Builder
public class PublicQueueDisplayItem {

    private String queueNumber;
    private UUID roomId;
    private String status;
    private Instant calledAt;

    public static PublicQueueDisplayItem from(QueueTicket ticket) {
        return PublicQueueDisplayItem.builder()
                .queueNumber(ticket.getQueueNumber())
                .roomId(ticket.getRoomId())
                .status(ticket.getStatus())
                .calledAt(ticket.getCalledAt())
                .build();
    }
}
