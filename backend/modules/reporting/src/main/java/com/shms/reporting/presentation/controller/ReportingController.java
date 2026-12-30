package com.shms.reporting.presentation.controller;

import com.shms.common.i18n.MessageResolver;
import com.shms.common.response.ApiResponse;
import com.shms.common.response.PageResponse;
import com.shms.reporting.application.usecase.GetFinancialReportUseCase;
import com.shms.reporting.application.usecase.GetOperationalReportUseCase;
import com.shms.reporting.domain.model.DailyFinancialStats;
import com.shms.reporting.domain.model.DailyOperationalStats;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

/**
 * REST controller exposing operational and financial read-model reports.
 */
@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
public class ReportingController {

    private final GetOperationalReportUseCase operationalReportUseCase;
    private final GetFinancialReportUseCase financialReportUseCase;
    private final MessageResolver messageResolver;

    @GetMapping("/operational")
    @PreAuthorize("hasAnyRole('ADMIN', 'DEPARTMENT_MANAGER')")
    public ResponseEntity<ApiResponse<PageResponse<DailyOperationalStats>>> getOperational(
            @RequestParam LocalDate from, @RequestParam LocalDate to, Pageable pageable) {
        PageResponse<DailyOperationalStats> data = operationalReportUseCase.execute(from, to, pageable);
        return ResponseEntity.ok(ApiResponse.ok(
                HttpStatus.OK.value(), messageResolver.resolve("reporting.operational.list"), data));
    }

    @GetMapping("/financial")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PageResponse<DailyFinancialStats>>> getFinancial(
            @RequestParam LocalDate from, @RequestParam LocalDate to, Pageable pageable) {
        PageResponse<DailyFinancialStats> data = financialReportUseCase.execute(from, to, pageable);
        return ResponseEntity.ok(ApiResponse.ok(
                HttpStatus.OK.value(), messageResolver.resolve("reporting.financial.list"), data));
    }
}
