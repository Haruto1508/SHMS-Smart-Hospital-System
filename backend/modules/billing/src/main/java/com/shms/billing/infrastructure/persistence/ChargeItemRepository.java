package com.shms.billing.infrastructure.persistence;

import com.shms.billing.domain.model.ChargeItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ChargeItemRepository extends JpaRepository<ChargeItem, UUID> {
    Optional<ChargeItem> findByIdempotencyKey(String idempotencyKey);
}
