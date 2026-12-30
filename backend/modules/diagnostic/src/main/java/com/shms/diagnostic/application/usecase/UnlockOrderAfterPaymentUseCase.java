package com.shms.diagnostic.application.usecase;

import com.shms.common.exception.ResourceNotFoundException;
import com.shms.diagnostic.domain.exception.DiagnosticErrorCode;
import com.shms.diagnostic.domain.model.DiagnosticOrder;
import com.shms.diagnostic.infrastructure.persistence.DiagnosticOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

/**
 * Unlocks a prepaid diagnostic order once billing confirms {@code PaymentSucceeded}.
 */
@Service
@RequiredArgsConstructor
public class UnlockOrderAfterPaymentUseCase {

    private final DiagnosticOrderRepository orderRepository;

    @Transactional
    public DiagnosticOrder execute(UUID orderId) {
        DiagnosticOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException(DiagnosticErrorCode.ORDER_NOT_FOUND));
        if ("BLOCKED".equals(order.getStatus())) {
            order.setStatus("READY");
            order.setUpdatedAt(Instant.now());
            return orderRepository.save(order);
        }
        return order;
    }
}
