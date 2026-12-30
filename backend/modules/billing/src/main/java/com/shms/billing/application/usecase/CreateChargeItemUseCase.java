package com.shms.billing.application.usecase;

import com.shms.billing.domain.model.ChargeItem;
import com.shms.billing.infrastructure.persistence.ChargeItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Idempotently creates a chargeable item generated from clinical, diagnostic, or pharmacy events.
 */
@Service
@RequiredArgsConstructor
public class CreateChargeItemUseCase {

    private final ChargeItemRepository chargeItemRepository;

    @Transactional
    public ChargeItem execute(UUID visitId, String sourceType, UUID sourceId,
                              String description, BigDecimal amount, String idempotencyKey) {
        return chargeItemRepository.findByIdempotencyKey(idempotencyKey).orElseGet(() ->
                chargeItemRepository.save(ChargeItem.builder()
                        .id(UUID.randomUUID())
                        .visitId(visitId)
                        .sourceType(sourceType.trim().toUpperCase())
                        .sourceId(sourceId)
                        .idempotencyKey(idempotencyKey)
                        .description(description.trim())
                        .amount(amount)
                        .currency("VND")
                        .status("PENDING")
                        .createdAt(Instant.now())
                        .build()));
    }
}
