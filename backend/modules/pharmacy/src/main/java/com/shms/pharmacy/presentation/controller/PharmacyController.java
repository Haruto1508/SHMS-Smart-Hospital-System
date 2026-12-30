package com.shms.pharmacy.presentation.controller;

import com.shms.common.i18n.MessageResolver;
import com.shms.common.response.ApiResponse;
import com.shms.observability.CorrelationConstants;
import com.shms.pharmacy.application.usecase.DispenseMedicationUseCase;
import com.shms.pharmacy.application.usecase.ReserveStockUseCase;
import com.shms.pharmacy.domain.model.DispenseRecord;
import com.shms.pharmacy.domain.model.MedicationBatch;
import com.shms.pharmacy.infrastructure.persistence.MedicationBatchRepository;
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
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/pharmacy")
@RequiredArgsConstructor
public class PharmacyController {

    private final ReserveStockUseCase reserveStockUseCase;
    private final DispenseMedicationUseCase dispenseMedicationUseCase;
    private final MedicationBatchRepository batchRepository;
    private final MessageResolver messageResolver;

    @GetMapping("/batches")
    @PreAuthorize("hasAnyRole('PHARMACIST', 'ADMIN')")
    public ResponseEntity<ApiResponse<PageResponse<MedicationBatch>>> listBatches(Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(HttpStatus.OK.value(),
                messageResolver.resolve("pharmacy.stock.reserved"),
                PaginationUtils.fromPage(batchRepository.findAll(pageable), b -> b)));
    }

    @PostMapping("/batches/{batchId}/reserve")
    @PreAuthorize("hasAnyRole('PHARMACIST', 'ADMIN')")
    public ResponseEntity<ApiResponse<MedicationBatch>> reserveStock(
            @PathVariable UUID batchId, @RequestParam int qty) {
        MedicationBatch data = reserveStockUseCase.execute(batchId, qty);
        return ResponseEntity.ok(ApiResponse.ok(
                HttpStatus.OK.value(), messageResolver.resolve("pharmacy.stock.reserved"), data));
    }

    @PostMapping("/batches/{batchId}/dispense")
    @PreAuthorize("hasRole('PHARMACIST')")
    public ResponseEntity<ApiResponse<DispenseRecord>> dispense(
            @PathVariable UUID batchId,
            @RequestHeader(CorrelationConstants.HEADER_IDEMPOTENCY_KEY) String idempotencyKey,
            @RequestParam UUID prescriptionId,
            @RequestParam int qty,
            @RequestParam UUID pharmacistId,
            @RequestParam(defaultValue = "false") boolean partial) {
        DispenseRecord data = dispenseMedicationUseCase.execute(batchId, prescriptionId, qty, pharmacistId, idempotencyKey, partial);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(HttpStatus.CREATED.value(), messageResolver.resolve("pharmacy.stock.reserved"), data));
    }
}
