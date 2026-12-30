package com.shms.hr.presentation.controller;

import com.shms.common.i18n.MessageResolver;
import com.shms.common.response.ApiResponse;
import com.shms.common.response.PageResponse;
import com.shms.hr.application.usecase.ApproveLeaveRequestUseCase;
import com.shms.hr.application.usecase.ApprovePayrollUseCase;
import com.shms.hr.application.usecase.CreatePayrollUseCase;
import com.shms.hr.application.usecase.ListLeaveRequestsUseCase;
import com.shms.hr.application.usecase.SubmitLeaveRequestUseCase;
import com.shms.hr.domain.model.LeaveRequest;
import com.shms.hr.domain.model.Payroll;
import com.shms.hr.infrastructure.persistence.LeaveRequestRepository;
import com.shms.hr.infrastructure.persistence.PayrollRepository;
import com.shms.common.util.PaginationUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * REST controller for HR leave requests and payroll approval workflows.
 */
@RestController
@RequestMapping("/api/v1/hr")
@RequiredArgsConstructor
public class HrController {

    private final SubmitLeaveRequestUseCase submitLeaveUseCase;
    private final ApproveLeaveRequestUseCase approveLeaveUseCase;
    private final ListLeaveRequestsUseCase listLeavesUseCase;
    private final CreatePayrollUseCase createPayrollUseCase;
    private final ApprovePayrollUseCase approvePayrollUseCase;
    private final LeaveRequestRepository leaveRepository;
    private final PayrollRepository payrollRepository;
    private final MessageResolver messageResolver;

    @GetMapping("/leaves/all")
    @PreAuthorize("hasAnyRole('HR_MANAGER', 'DEPARTMENT_MANAGER', 'ADMIN')")
    public ResponseEntity<ApiResponse<PageResponse<LeaveRequest>>> listAllLeaves(Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(HttpStatus.OK.value(),
                messageResolver.resolve("hr.leave.list"),
                PaginationUtils.fromPage(leaveRepository.findAll(pageable), l -> l)));
    }

    @GetMapping("/payrolls")
    @PreAuthorize("hasAnyRole('HR_MANAGER', 'ADMIN')")
    public ResponseEntity<ApiResponse<PageResponse<Payroll>>> listPayrolls(Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(HttpStatus.OK.value(),
                messageResolver.resolve("hr.payroll.created"),
                PaginationUtils.fromPage(payrollRepository.findAll(pageable), p -> p)));
    }

    @PostMapping("/leaves")
    public ResponseEntity<ApiResponse<LeaveRequest>> submitLeave(
            @RequestParam UUID staffId,
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate,
            @RequestParam(required = false) String reason) {
        LeaveRequest data = submitLeaveUseCase.execute(staffId, startDate, endDate, reason);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(HttpStatus.CREATED.value(), messageResolver.resolve("hr.leave.submitted"), data));
    }

    @GetMapping("/leaves")
    public ResponseEntity<ApiResponse<PageResponse<LeaveRequest>>> listLeaves(
            @RequestParam UUID staffId, Pageable pageable) {
        PageResponse<LeaveRequest> data = listLeavesUseCase.execute(staffId, pageable);
        return ResponseEntity.ok(ApiResponse.ok(HttpStatus.OK.value(), messageResolver.resolve("hr.leave.list"), data));
    }

    @PostMapping("/leaves/{id}/approve")
    @PreAuthorize("hasAnyRole('HR_MANAGER', 'DEPARTMENT_MANAGER', 'ADMIN')")
    public ResponseEntity<ApiResponse<LeaveRequest>> approveLeave(
            @PathVariable UUID id, @RequestParam UUID approverId) {
        LeaveRequest data = approveLeaveUseCase.execute(id, approverId);
        return ResponseEntity.ok(ApiResponse.ok(HttpStatus.OK.value(), messageResolver.resolve("hr.leave.approved"), data));
    }

    @PostMapping("/payrolls")
    @PreAuthorize("hasAnyRole('HR_MANAGER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Payroll>> createPayroll(
            @RequestParam String periodCode,
            @RequestParam BigDecimal totalAmount,
            @RequestParam(required = false) String currency) {
        Payroll data = createPayrollUseCase.execute(periodCode, totalAmount, currency);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(HttpStatus.CREATED.value(), messageResolver.resolve("hr.payroll.created"), data));
    }

    @PostMapping("/payrolls/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Payroll>> approvePayroll(
            @PathVariable UUID id, @RequestParam UUID approverId) {
        Payroll data = approvePayrollUseCase.execute(id, approverId);
        return ResponseEntity.ok(ApiResponse.ok(HttpStatus.OK.value(), messageResolver.resolve("hr.payroll.approved"), data));
    }
}
