package com.shms.diagnostic.application.usecase;

import com.shms.common.exception.ConflictException;
import com.shms.common.exception.ResourceNotFoundException;
import com.shms.diagnostic.application.util.SpecimenCodeUtils;
import com.shms.diagnostic.domain.exception.DiagnosticErrorCode;
import com.shms.diagnostic.domain.model.DiagnosticOrder;
import com.shms.diagnostic.domain.model.Specimen;
import com.shms.diagnostic.infrastructure.persistence.DiagnosticOrderRepository;
import com.shms.diagnostic.infrastructure.persistence.SpecimenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

/**
 * Collects and labels a lab specimen only if the order is unlocked (paid or POSTPAY).
 */
@Service
@RequiredArgsConstructor
public class CollectSpecimenUseCase {

    private final DiagnosticOrderRepository orderRepository;
    private final SpecimenRepository specimenRepository;

    @Transactional
    public Specimen execute(UUID orderId, String specimenType, UUID collectedBy) {
        DiagnosticOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException(DiagnosticErrorCode.ORDER_NOT_FOUND));

        if ("BLOCKED".equals(order.getStatus())) {
            throw new ConflictException(DiagnosticErrorCode.PAYMENT_REQUIRED);
        }

        Instant now = Instant.now();
        order.setStatus("IN_PROGRESS");
        order.setUpdatedAt(now);
        orderRepository.save(order);

        return specimenRepository.save(Specimen.builder()
                .id(UUID.randomUUID())
                .orderId(order.getId())
                .specimenCode(SpecimenCodeUtils.generateSpecimenCode(now))
                .specimenType(specimenType.trim().toUpperCase())
                .qualityStatus("COLLECTED")
                .collectedBy(collectedBy)
                .collectedAt(now)
                .build());
    }
}
