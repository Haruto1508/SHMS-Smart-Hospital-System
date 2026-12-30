package com.shms.billing.application.usecase;

import com.shms.billing.domain.model.Invoice;
import com.shms.billing.domain.model.Payment;
import com.shms.billing.infrastructure.persistence.InvoiceRepository;
import com.shms.billing.infrastructure.persistence.PaymentRepository;
import com.shms.common.exception.BaseBusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RecordPaymentUseCaseTest {

    @Mock
    private InvoiceRepository invoiceRepository;

    @Mock
    private PaymentRepository paymentRepository;

    @InjectMocks
    private RecordPaymentUseCase useCase;

    @Test
    void execute_shouldMarkInvoicePaidOnExactRemainingBalance() {
        UUID invoiceId = UUID.randomUUID();
        Invoice invoice = Invoice.builder()
                .id(invoiceId)
                .totalAmount(new BigDecimal("250000.0000"))
                .paidAmount(BigDecimal.ZERO)
                .status("UNPAID")
                .build();

        when(paymentRepository.findByIdempotencyKey("pay-1")).thenReturn(Optional.empty());
        when(invoiceRepository.findByIdForUpdate(invoiceId)).thenReturn(Optional.of(invoice));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(inv -> inv.getArgument(0));
        when(invoiceRepository.save(any(Invoice.class))).thenAnswer(inv -> inv.getArgument(0));

        useCase.execute(invoiceId, new BigDecimal("250000.0000"), "CASH", UUID.randomUUID(), "pay-1");
        assertEquals("PAID", invoice.getStatus());
    }

    @Test
    void execute_shouldRejectOverpayment() {
        UUID invoiceId = UUID.randomUUID();
        Invoice invoice = Invoice.builder()
                .id(invoiceId)
                .totalAmount(new BigDecimal("100000.0000"))
                .paidAmount(BigDecimal.ZERO)
                .status("UNPAID")
                .build();

        when(paymentRepository.findByIdempotencyKey("pay-2")).thenReturn(Optional.empty());
        when(invoiceRepository.findByIdForUpdate(invoiceId)).thenReturn(Optional.of(invoice));

        assertThrows(BaseBusinessException.class,
                () -> useCase.execute(invoiceId, new BigDecimal("150000.0000"), "CASH", UUID.randomUUID(), "pay-2"));
    }
}
