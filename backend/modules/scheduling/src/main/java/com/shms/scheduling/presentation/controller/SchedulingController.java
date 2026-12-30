package com.shms.scheduling.presentation.controller;

import com.shms.common.response.ApiResponse;
import com.shms.common.response.FrontendMessageResponse;
import com.shms.common.response.PageResponse;
import com.shms.scheduling.application.usecase.AssignStaffUseCase;
import com.shms.scheduling.application.usecase.CreateShiftUseCase;
import com.shms.scheduling.application.usecase.ListShiftsUseCase;
import com.shms.scheduling.application.usecase.PublishShiftUseCase;
import com.shms.scheduling.application.usecase.QueryAvailabilityUseCase;
import com.shms.scheduling.application.usecase.ReportDoctorAbsenceUseCase;
import com.shms.scheduling.domain.i18n.SchedulingResponseMessageCode;
import com.shms.scheduling.domain.model.StaffAssignment;
import com.shms.scheduling.domain.model.WorkingShift;
import com.shms.scheduling.presentation.request.AssignStaffRequest;
import com.shms.scheduling.presentation.request.CreateShiftRequest;
import com.shms.scheduling.presentation.request.ReportAbsenceRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.UUID;

/**
 * REST controller for workforce scheduling and availability commands.
 */
@RestController
@RequestMapping("/api/v1/scheduling")
@RequiredArgsConstructor
public class SchedulingController {

    private final CreateShiftUseCase createShiftUseCase;
    private final ListShiftsUseCase listShiftsUseCase;
    private final PublishShiftUseCase publishShiftUseCase;
    private final AssignStaffUseCase assignStaffUseCase;
    private final ReportDoctorAbsenceUseCase reportDoctorAbsenceUseCase;
    private final QueryAvailabilityUseCase queryAvailabilityUseCase;
    private final FrontendMessageResponse response;

    @GetMapping("/shifts")
    @PreAuthorize("hasAnyRole('STAFF_COORDINATOR', 'DEPARTMENT_MANAGER', 'ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<ApiResponse<PageResponse<WorkingShift>>> listShifts(Pageable pageable) {
        return response.ok(SchedulingResponseMessageCode.AVAILABILITY_LIST, listShiftsUseCase.execute(pageable));
    }

    @PostMapping("/shifts")
    @PreAuthorize("hasAnyRole('STAFF_COORDINATOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<WorkingShift>> createShift(@Valid @RequestBody CreateShiftRequest request) {
        return response.created(SchedulingResponseMessageCode.SHIFT_CREATED, createShiftUseCase.execute(request));
    }

    @PostMapping("/shifts/{id}/publish")
    @PreAuthorize("hasAnyRole('STAFF_COORDINATOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<WorkingShift>> publishShift(@PathVariable UUID id) {
        return response.ok(SchedulingResponseMessageCode.SHIFT_PUBLISHED, publishShiftUseCase.execute(id));
    }

    @PostMapping("/shifts/{id}/assignments")
    @PreAuthorize("hasAnyRole('STAFF_COORDINATOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<StaffAssignment>> assignStaff(
            @PathVariable UUID id,
            @Valid @RequestBody AssignStaffRequest request) {
        return response.created(SchedulingResponseMessageCode.STAFF_ASSIGNED, assignStaffUseCase.execute(id, request));
    }

    @PostMapping("/shifts/{id}/report-absence")
    @PreAuthorize("hasAnyRole('STAFF_COORDINATOR', 'DEPARTMENT_MANAGER', 'ADMIN')")
    public ResponseEntity<ApiResponse<StaffAssignment>> reportAbsence(
            @PathVariable UUID id,
            @Valid @RequestBody ReportAbsenceRequest request) {
        return response.ok(SchedulingResponseMessageCode.ABSENCE_REPORTED, reportDoctorAbsenceUseCase.execute(id, request));
    }

    @GetMapping("/availability")
    public ResponseEntity<ApiResponse<PageResponse<WorkingShift>>> getAvailability(
            @RequestParam UUID departmentId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            Pageable pageable) {
        return response.ok(SchedulingResponseMessageCode.AVAILABILITY_LIST,
                queryAvailabilityUseCase.execute(departmentId, date, pageable));
    }
}
