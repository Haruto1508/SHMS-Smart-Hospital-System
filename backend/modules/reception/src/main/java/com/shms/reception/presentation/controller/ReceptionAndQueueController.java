package com.shms.reception.presentation.controller;

import com.shms.common.response.ApiResponse;
import com.shms.common.response.FrontendMessageResponse;
import com.shms.common.response.PageResponse;
import com.shms.observability.CorrelationConstants;
import com.shms.reception.application.usecase.CallQueueTicketUseCase;
import com.shms.reception.application.usecase.CompleteQueueTicketUseCase;
import com.shms.reception.application.usecase.GetPublicQueueDisplayUseCase;
import com.shms.reception.application.usecase.ListQueueTicketsUseCase;
import com.shms.reception.application.usecase.MarkQueueMissedUseCase;
import com.shms.reception.application.usecase.RecallQueueTicketUseCase;
import com.shms.reception.application.usecase.RegisterCheckInAndIssueTicketUseCase;
import com.shms.reception.application.usecase.RequeueTicketUseCase;
import com.shms.reception.application.usecase.StartQueueServiceUseCase;
import com.shms.reception.domain.i18n.ReceptionResponseMessageCode;
import com.shms.reception.domain.model.QueueTicket;
import com.shms.reception.presentation.request.CheckInRequest;
import com.shms.reception.presentation.response.PublicQueueDisplayItem;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * REST controller for reception intake, full queue lifecycle commands, and sanitized public display boards.
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class ReceptionAndQueueController {

    private final RegisterCheckInAndIssueTicketUseCase checkInUseCase;
    private final CallQueueTicketUseCase callTicketUseCase;
    private final StartQueueServiceUseCase startServiceUseCase;
    private final MarkQueueMissedUseCase markMissedUseCase;
    private final RecallQueueTicketUseCase recallTicketUseCase;
    private final RequeueTicketUseCase requeueTicketUseCase;
    private final CompleteQueueTicketUseCase completeTicketUseCase;
    private final ListQueueTicketsUseCase listTicketsUseCase;
    private final GetPublicQueueDisplayUseCase publicDisplayUseCase;
    private final FrontendMessageResponse response;

    @PostMapping("/reception/check-in")
    @PreAuthorize("hasAnyRole('RECEPTIONIST', 'ADMIN')")
    public ResponseEntity<ApiResponse<QueueTicket>> checkIn(
            @RequestHeader(CorrelationConstants.HEADER_IDEMPOTENCY_KEY) String idempotencyKey,
            @Valid @RequestBody CheckInRequest request) {
        QueueTicket ticket = checkInUseCase.execute(request, idempotencyKey);
        String code = request.getAppointmentId() != null
                ? ReceptionResponseMessageCode.CHECKIN_COMPLETED
                : ReceptionResponseMessageCode.WALKIN_REGISTERED;
        return response.created(code, ticket);
    }

    @PostMapping("/queues/{ticketId}/call")
    @PreAuthorize("hasAnyRole('RECEPTIONIST', 'DOCTOR', 'NURSE', 'LAB_TECHNICIAN', 'RADIOLOGY_TECHNICIAN', 'PHARMACIST', 'CASHIER')")
    public ResponseEntity<ApiResponse<QueueTicket>> callTicket(@PathVariable UUID ticketId, @RequestParam UUID staffId) {
        return response.ok(ReceptionResponseMessageCode.QUEUE_CALLED, callTicketUseCase.execute(ticketId, staffId));
    }

    @PostMapping("/queues/{ticketId}/start")
    @PreAuthorize("hasAnyRole('RECEPTIONIST', 'DOCTOR', 'NURSE', 'LAB_TECHNICIAN', 'RADIOLOGY_TECHNICIAN', 'PHARMACIST', 'CASHIER')")
    public ResponseEntity<ApiResponse<QueueTicket>> startService(@PathVariable UUID ticketId) {
        return response.ok(ReceptionResponseMessageCode.QUEUE_CALLED, startServiceUseCase.execute(ticketId));
    }

    @PostMapping("/queues/{ticketId}/mark-missed")
    @PreAuthorize("hasAnyRole('RECEPTIONIST', 'DOCTOR', 'NURSE', 'LAB_TECHNICIAN', 'RADIOLOGY_TECHNICIAN', 'PHARMACIST', 'CASHIER')")
    public ResponseEntity<ApiResponse<QueueTicket>> markMissed(@PathVariable UUID ticketId) {
        return response.ok(ReceptionResponseMessageCode.QUEUE_MISSED, markMissedUseCase.execute(ticketId));
    }

    @PostMapping("/queues/{ticketId}/recall")
    @PreAuthorize("hasAnyRole('RECEPTIONIST', 'DOCTOR', 'NURSE', 'LAB_TECHNICIAN', 'RADIOLOGY_TECHNICIAN', 'PHARMACIST', 'CASHIER')")
    public ResponseEntity<ApiResponse<QueueTicket>> recallTicket(@PathVariable UUID ticketId) {
        return response.ok(ReceptionResponseMessageCode.QUEUE_RECALLED, recallTicketUseCase.execute(ticketId));
    }

    @PostMapping("/queues/{ticketId}/requeue")
    @PreAuthorize("hasAnyRole('RECEPTIONIST', 'ADMIN')")
    public ResponseEntity<ApiResponse<QueueTicket>> requeueTicket(
            @PathVariable UUID ticketId, @RequestParam(required = false) String reason) {
        return response.ok(ReceptionResponseMessageCode.QUEUE_RECALLED, requeueTicketUseCase.execute(ticketId, reason));
    }

    @PostMapping("/queues/{ticketId}/complete")
    @PreAuthorize("hasAnyRole('RECEPTIONIST', 'DOCTOR', 'NURSE', 'LAB_TECHNICIAN', 'RADIOLOGY_TECHNICIAN', 'PHARMACIST', 'CASHIER')")
    public ResponseEntity<ApiResponse<QueueTicket>> completeTicket(@PathVariable UUID ticketId) {
        return response.ok(ReceptionResponseMessageCode.QUEUE_COMPLETED, completeTicketUseCase.execute(ticketId));
    }

    @GetMapping("/queues/manage")
    @PreAuthorize("hasAnyRole('RECEPTIONIST', 'DOCTOR', 'NURSE', 'LAB_TECHNICIAN', 'RADIOLOGY_TECHNICIAN', 'PHARMACIST', 'CASHIER', 'ADMIN')")
    public ResponseEntity<ApiResponse<PageResponse<QueueTicket>>> listForStaff(
            @RequestParam(required = false) UUID departmentId, Pageable pageable) {
        return response.ok(ReceptionResponseMessageCode.QUEUE_DISPLAY, listTicketsUseCase.execute(departmentId, pageable));
    }

    @GetMapping("/queues/public-display")
    public ResponseEntity<ApiResponse<PageResponse<PublicQueueDisplayItem>>> getPublicDisplay(
            @RequestParam UUID departmentId, Pageable pageable) {
        return response.ok(ReceptionResponseMessageCode.QUEUE_DISPLAY, publicDisplayUseCase.execute(departmentId, pageable));
    }
}
