package com.shms.appointment.presentation.controller;

import com.shms.appointment.application.usecase.CancelAppointmentUseCase;
import com.shms.appointment.application.usecase.ConfirmAppointmentUseCase;
import com.shms.appointment.application.usecase.HoldSlotUseCase;
import com.shms.appointment.application.usecase.ListAvailableSlotsUseCase;
import com.shms.appointment.domain.i18n.AppointmentResponseMessageCode;
import com.shms.appointment.domain.model.Appointment;
import com.shms.appointment.domain.model.AppointmentSlot;
import com.shms.appointment.domain.model.SlotHold;
import com.shms.appointment.presentation.request.CancelAppointmentRequest;
import com.shms.appointment.presentation.request.ConfirmAppointmentRequest;
import com.shms.appointment.presentation.request.HoldSlotRequest;
import com.shms.common.response.ApiResponse;
import com.shms.common.response.FrontendMessageResponse;
import com.shms.common.response.PageResponse;
import com.shms.observability.CorrelationConstants;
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

import java.time.Instant;
import java.util.UUID;

/**
 * REST controller for command-oriented appointment booking operations.
 */
@RestController
@RequestMapping("/api/v1/appointments")
@RequiredArgsConstructor
public class AppointmentController {

    private final ListAvailableSlotsUseCase listAvailableSlotsUseCase;
    private final HoldSlotUseCase holdSlotUseCase;
    private final ConfirmAppointmentUseCase confirmAppointmentUseCase;
    private final CancelAppointmentUseCase cancelAppointmentUseCase;
    private final FrontendMessageResponse response;

    @GetMapping("/slots")
    @PreAuthorize("hasAnyRole('PATIENT', 'RECEPTIONIST', 'STAFF_COORDINATOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<PageResponse<AppointmentSlot>>> listSlots(
            @RequestParam UUID departmentId,
            @RequestParam Instant from,
            @RequestParam Instant to,
            Pageable pageable) {
        return response.ok(AppointmentResponseMessageCode.SLOTS_LIST,
                listAvailableSlotsUseCase.execute(departmentId, from, to, pageable));
    }

    @PostMapping("/holds")
    @PreAuthorize("hasAnyRole('PATIENT', 'RECEPTIONIST')")
    public ResponseEntity<ApiResponse<SlotHold>> holdSlot(
            @RequestHeader(CorrelationConstants.HEADER_IDEMPOTENCY_KEY) String idempotencyKey,
            @Valid @RequestBody HoldSlotRequest request) {
        return response.created(AppointmentResponseMessageCode.HOLD_CREATED,
                holdSlotUseCase.execute(request, idempotencyKey));
    }

    @PostMapping("/confirm")
    @PreAuthorize("hasAnyRole('PATIENT', 'RECEPTIONIST')")
    public ResponseEntity<ApiResponse<Appointment>> confirmAppointment(
            @RequestHeader(CorrelationConstants.HEADER_IDEMPOTENCY_KEY) String idempotencyKey,
            @Valid @RequestBody ConfirmAppointmentRequest request) {
        return response.created(AppointmentResponseMessageCode.CONFIRMED,
                confirmAppointmentUseCase.execute(request, idempotencyKey));
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('PATIENT', 'RECEPTIONIST', 'STAFF_COORDINATOR')")
    public ResponseEntity<ApiResponse<Appointment>> cancelAppointment(
            @PathVariable UUID id,
            @Valid @RequestBody CancelAppointmentRequest request) {
        return response.ok(AppointmentResponseMessageCode.CANCELLED,
                cancelAppointmentUseCase.execute(id, request));
    }
}
