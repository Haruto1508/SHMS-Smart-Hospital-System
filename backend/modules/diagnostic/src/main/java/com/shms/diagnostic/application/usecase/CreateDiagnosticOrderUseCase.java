package com.shms.diagnostic.application.usecase;

import com.shms.common.exception.ConflictException;
import com.shms.diagnostic.domain.exception.DiagnosticErrorCode;
import com.shms.diagnostic.domain.model.DiagnosticOrder;
import com.shms.diagnostic.infrastructure.persistence.DiagnosticOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

/**
 * Creates a diagnostic order from a clinical service request.
 * Orders with {@code PREPAY} policy start as {@code BLOCKED} until payment succeeds.
 */
@Service
@RequiredArgsConstructor
public class CreateDiagnosticOrderUseCase {

    private final DiagnosticOrderRepository orderRepository;

    @Transactional
    public DiagnosticOrder execute(UUID serviceRequestId, UUID visitId, UUID patientId,
                                   String orderType, String paymentPolicy) {
        if (orderRepository.existsByServiceRequestId(serviceRequestId)) {
            throw new ConflictException(DiagnosticErrorCode.DUPLICATE_ORDER);
        }

        String policy = paymentPolicy == null ? "PREPAY" : paymentPolicy.trim().toUpperCase();
        String initialStatus = "PREPAY".equals(policy) ? "BLOCKED" : "READY";
        Instant now = Instant.now();

        return orderRepository.save(DiagnosticOrder.builder()
                .id(UUID.randomUUID())
                .serviceRequestId(serviceRequestId)
                .visitId(visitId)
                .patientId(patientId)
                .orderType(orderType.trim().toUpperCase())
                .paymentPolicy(policy)
                .status(initialStatus)
                .createdAt(now)
                .updatedAt(now)
                .build());
    }
}
