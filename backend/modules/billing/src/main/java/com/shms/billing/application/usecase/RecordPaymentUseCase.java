package com.shms.billing.application.usecase;

import com.shms.billing.domain.exception.BillingErrorCode;
import com.shms.billing.domain.model.Invoice;
import com.shms.billing.domain.model.Payment;
import com.shms.billing.infrastructure.persistence.InvoiceRepository;
import com.shms.billing.infrastructure.persistence.PaymentRepository;
import com.shms.common.exception.BaseBusinessException;
import com.shms.common.exception.ConflictException;
import com.shms.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/**
 * Records an idempotent payment against an invoice using exact {@link BigDecimal} math.
 * Prevents duplicate payments and overpayments under concurrent cashier submissions.
 */
@Service
@RequiredArgsConstructor
public class RecordPaymentUseCase {

    private final InvoiceRepository invoiceRepository;
    private final PaymentRepository paymentRepository;

    @Transactional
    public Payment execute(UUID invoiceId, BigDecimal amount, String method, UUID cashierId, String idempotencyKey) {
        Optional<Payment> existing = paymentRepository.findByIdempotencyKey(idempotencyKey);
        if (existing.isPresent()) {
            return existing.get();
        }

        Invoice invoice = invoiceRepository.findByIdForUpdate(invoiceId)
                .orElseThrow(() -> new ResourceNotFoundException(BillingErrorCode.INVOICE_NOT_FOUND));

        if ("PAID".equals(invoice.getStatus())) {
            throw new ConflictException(BillingErrorCode.INVOICE_ALREADY_PAID);
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0
                || amount.compareTo(invoice.remainingBalance()) > 0) {
            throw new BaseBusinessException(BillingErrorCode.INVALID_PAYMENT_AMOUNT);
        }

        Instant now = Instant.now();
        Payment payment = paymentRepository.save(Payment.builder()
                .id(UUID.randomUUID())
                .invoiceId(invoice.getId())
                .idempotencyKey(idempotencyKey)
                .method(method.trim().toUpperCase())
                .amount(amount)
                .status("SUCCESS")
                .cashierId(cashierId)
                .createdAt(now)
                .build());

        BigDecimal newPaid = invoice.getPaidAmount().add(amount);
        invoice.setPaidAmount(newPaid);
        invoice.setStatus(newPaid.compareTo(invoice.getTotalAmount()) == 0 ? "PAID" : "PARTIALLY_PAID");
        invoice.setUpdatedAt(now);
        invoiceRepository.save(invoice);

        return payment;
    }
}
