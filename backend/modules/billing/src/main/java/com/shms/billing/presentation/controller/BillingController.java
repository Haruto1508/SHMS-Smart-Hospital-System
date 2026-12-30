package com.shms.billing.presentation.controller;

import com.shms.billing.application.usecase.CreateChargeItemUseCase;
import com.shms.billing.application.usecase.RecordPaymentUseCase;
import com.shms.billing.domain.model.ChargeItem;
import com.shms.billing.domain.model.Invoice;
import com.shms.billing.domain.model.Payment;
import com.shms.billing.infrastructure.persistence.ChargeItemRepository;
import com.shms.billing.infrastructure.persistence.InvoiceRepository;
import com.shms.common.i18n.MessageResolver;
import com.shms.common.response.ApiResponse;
import com.shms.common.response.PageResponse;
import com.shms.common.util.PaginationUtils;
import com.shms.observability.CorrelationConstants;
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

import java.math.BigDecimal;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/billing")
@RequiredArgsConstructor
public class BillingController {

    private final CreateChargeItemUseCase createChargeItemUseCase;
    private final RecordPaymentUseCase recordPaymentUseCase;
    private final ChargeItemRepository chargeItemRepository;
    private final InvoiceRepository invoiceRepository;
    private final MessageResolver messageResolver;

    @GetMapping("/charge-items")
    @PreAuthorize("hasAnyRole('CASHIER', 'ADMIN')")
    public ResponseEntity<ApiResponse<PageResponse<ChargeItem>>> listChargeItems(Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(HttpStatus.OK.value(),
                messageResolver.resolve("billing.payment.recorded"),
                PaginationUtils.fromPage(chargeItemRepository.findAll(pageable), c -> c)));
    }

    @GetMapping("/invoices")
    @PreAuthorize("hasAnyRole('CASHIER', 'PATIENT', 'ADMIN')")
    public ResponseEntity<ApiResponse<PageResponse<Invoice>>> listInvoices(Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(HttpStatus.OK.value(),
                messageResolver.resolve("billing.payment.recorded"),
                PaginationUtils.fromPage(invoiceRepository.findAll(pageable), i -> i)));
    }

    @PostMapping("/charge-items")
    @PreAuthorize("hasAnyRole('SYSTEM', 'CASHIER', 'PHARMACIST', 'ADMIN')")
    public ResponseEntity<ApiResponse<ChargeItem>> createChargeItem(
            @RequestHeader(CorrelationConstants.HEADER_IDEMPOTENCY_KEY) String idempotencyKey,
            @RequestParam UUID visitId,
            @RequestParam String sourceType,
            @RequestParam UUID sourceId,
            @RequestParam String description,
            @RequestParam BigDecimal amount) {
        ChargeItem data = createChargeItemUseCase.execute(visitId, sourceType, sourceId, description, amount, idempotencyKey);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(HttpStatus.CREATED.value(), messageResolver.resolve("billing.payment.recorded"), data));
    }

    @PostMapping("/invoices/{invoiceId}/payments")
    @PreAuthorize("hasAnyRole('CASHIER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Payment>> recordPayment(
            @PathVariable UUID invoiceId,
            @RequestHeader(CorrelationConstants.HEADER_IDEMPOTENCY_KEY) String idempotencyKey,
            @RequestParam BigDecimal amount,
            @RequestParam String method,
            @RequestParam UUID cashierId) {
        Payment data = recordPaymentUseCase.execute(invoiceId, amount, method, cashierId, idempotencyKey);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(HttpStatus.CREATED.value(), messageResolver.resolve("billing.payment.recorded"), data));
    }
}
