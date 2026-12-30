package com.shms.reception.application.usecase;

import com.shms.common.exception.ConflictException;
import com.shms.reception.application.util.QueueNumberUtils;
import com.shms.reception.domain.exception.ReceptionErrorCode;
import com.shms.reception.domain.model.CheckInRecord;
import com.shms.reception.domain.model.QueueTicket;
import com.shms.reception.infrastructure.persistence.CheckInRecordRepository;
import com.shms.reception.infrastructure.persistence.QueueTicketRepository;
import com.shms.reception.presentation.request.CheckInRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/**
 * Idempotent use case for both booked appointment check-in and walk-in intake.
 * Guarantees at most one check-in record per appointment and issues the initial queue ticket.
 */
@Service
@RequiredArgsConstructor
public class RegisterCheckInAndIssueTicketUseCase {

    private final CheckInRecordRepository checkInRepository;
    private final QueueTicketRepository ticketRepository;

    @Transactional
    public QueueTicket execute(CheckInRequest request, String idempotencyKey) {
        Optional<CheckInRecord> existing = checkInRepository.findByIdempotencyKey(idempotencyKey);
        if (existing.isPresent()) {
            return ticketRepository.findAll().stream()
                    .filter(t -> t.getCheckInId().equals(existing.get().getId()))
                    .findFirst()
                    .orElseThrow();
        }

        if (request.getAppointmentId() != null && checkInRepository.existsByAppointmentId(request.getAppointmentId())) {
            throw new ConflictException(ReceptionErrorCode.DUPLICATE_CHECKIN);
        }

        Instant now = Instant.now();
        String source = request.getAppointmentId() != null ? "APPOINTMENT" : "WALK_IN";

        CheckInRecord record = checkInRepository.save(CheckInRecord.builder()
                .id(UUID.randomUUID())
                .appointmentId(request.getAppointmentId())
                .patientId(request.getPatientId())
                .departmentId(request.getDepartmentId())
                .roomId(request.getRoomId())
                .source(source)
                .idempotencyKey(idempotencyKey)
                .receptionistId(request.getReceptionistId())
                .checkedInAt(now)
                .build());

        long nextSeq = ticketRepository.countByDepartmentId(request.getDepartmentId()) + 1;
        String ticketNo = QueueNumberUtils.formatTicketNumber(request.getTicketPrefix(), nextSeq);

        return ticketRepository.save(QueueTicket.builder()
                .id(UUID.randomUUID())
                .checkInId(record.getId())
                .departmentId(request.getDepartmentId())
                .roomId(request.getRoomId())
                .queueNumber(ticketNo)
                .priority("APPOINTMENT".equals(source) ? 1 : 0)
                .status("WAITING")
                .missedCount(0)
                .createdAt(now)
                .build());
    }
}
