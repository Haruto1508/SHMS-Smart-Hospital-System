package com.shms.diagnostic.presentation.controller;

import com.shms.common.i18n.MessageResolver;
import com.shms.common.response.ApiResponse;
import com.shms.diagnostic.application.usecase.AmendDiagnosticResultUseCase;
import com.shms.diagnostic.application.usecase.CollectSpecimenUseCase;
import com.shms.diagnostic.application.usecase.CreateDiagnosticOrderUseCase;
import com.shms.diagnostic.application.usecase.UnlockOrderAfterPaymentUseCase;
import com.shms.diagnostic.application.usecase.VerifyDiagnosticResultUseCase;
import com.shms.diagnostic.domain.model.DiagnosticOrder;
import com.shms.diagnostic.domain.model.DiagnosticResult;
import com.shms.diagnostic.domain.model.Specimen;
import com.shms.diagnostic.infrastructure.persistence.DiagnosticOrderRepository;
import com.shms.diagnostic.infrastructure.persistence.DiagnosticResultRepository;
import com.shms.common.response.PageResponse;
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

import java.util.UUID;

/**
 * REST controller for diagnostic orders, specimens, payment unlocks, verification, and amendments.
 */
@RestController
@RequestMapping("/api/v1/diagnostics")
@RequiredArgsConstructor
public class DiagnosticController {

    private final CreateDiagnosticOrderUseCase createOrderUseCase;
    private final UnlockOrderAfterPaymentUseCase unlockOrderUseCase;
    private final CollectSpecimenUseCase collectSpecimenUseCase;
    private final VerifyDiagnosticResultUseCase verifyResultUseCase;
    private final AmendDiagnosticResultUseCase amendResultUseCase;
    private final DiagnosticOrderRepository orderRepository;
    private final DiagnosticResultRepository resultRepository;
    private final MessageResolver messageResolver;

    @GetMapping("/orders")
    @PreAuthorize("hasAnyRole('LAB_TECHNICIAN', 'RADIOLOGY_TECHNICIAN', 'DIAGNOSTIC_REVIEWER', 'DOCTOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<PageResponse<DiagnosticOrder>>> listOrders(Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(HttpStatus.OK.value(),
                messageResolver.resolve("diagnostic.order.created"),
                PaginationUtils.fromPage(orderRepository.findAll(pageable), o -> o)));
    }

    @GetMapping("/results")
    @PreAuthorize("hasAnyRole('LAB_TECHNICIAN', 'RADIOLOGY_TECHNICIAN', 'DIAGNOSTIC_REVIEWER', 'DOCTOR', 'PATIENT', 'ADMIN')")
    public ResponseEntity<ApiResponse<PageResponse<DiagnosticResult>>> listResults(Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(HttpStatus.OK.value(),
                messageResolver.resolve("diagnostic.result.verified"),
                PaginationUtils.fromPage(resultRepository.findAll(pageable), r -> r)));
    }

    @PostMapping("/orders")
    @PreAuthorize("hasAnyRole('SYSTEM', 'DOCTOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<DiagnosticOrder>> createOrder(
            @RequestParam UUID serviceRequestId,
            @RequestParam UUID visitId,
            @RequestParam UUID patientId,
            @RequestParam String orderType,
            @RequestParam(required = false) String paymentPolicy) {
        DiagnosticOrder data = createOrderUseCase.execute(serviceRequestId, visitId, patientId, orderType, paymentPolicy);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(HttpStatus.CREATED.value(), messageResolver.resolve("diagnostic.order.created"), data));
    }

    @PostMapping("/orders/{id}/unlock")
    @PreAuthorize("hasAnyRole('SYSTEM', 'CASHIER', 'ADMIN')")
    public ResponseEntity<ApiResponse<DiagnosticOrder>> unlockOrder(@PathVariable UUID id) {
        DiagnosticOrder data = unlockOrderUseCase.execute(id);
        return ResponseEntity.ok(ApiResponse.ok(HttpStatus.OK.value(), messageResolver.resolve("diagnostic.order.unlocked"), data));
    }

    @PostMapping("/orders/{id}/specimens")
    @PreAuthorize("hasAnyRole('LAB_TECHNICIAN', 'NURSE')")
    public ResponseEntity<ApiResponse<Specimen>> collectSpecimen(
            @PathVariable UUID id,
            @RequestParam String specimenType,
            @RequestParam UUID collectedBy) {
        Specimen data = collectSpecimenUseCase.execute(id, specimenType, collectedBy);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(HttpStatus.CREATED.value(), messageResolver.resolve("diagnostic.specimen.collected"), data));
    }

    @PostMapping("/results/{id}/verify")
    @PreAuthorize("hasRole('DIAGNOSTIC_REVIEWER')")
    public ResponseEntity<ApiResponse<DiagnosticResult>> verifyResult(
            @PathVariable UUID id, @RequestParam UUID reviewerId) {
        DiagnosticResult data = verifyResultUseCase.execute(id, reviewerId);
        return ResponseEntity.ok(ApiResponse.ok(HttpStatus.OK.value(), messageResolver.resolve("diagnostic.result.verified"), data));
    }

    @PostMapping("/results/{id}/amend")
    @PreAuthorize("hasRole('DIAGNOSTIC_REVIEWER')")
    public ResponseEntity<ApiResponse<DiagnosticResult>> amendResult(
            @PathVariable UUID id, @RequestParam String summary, @RequestParam UUID reviewerId) {
        DiagnosticResult data = amendResultUseCase.execute(id, summary, reviewerId);
        return ResponseEntity.ok(ApiResponse.ok(HttpStatus.OK.value(), messageResolver.resolve("diagnostic.result.amended"), data));
    }
}
