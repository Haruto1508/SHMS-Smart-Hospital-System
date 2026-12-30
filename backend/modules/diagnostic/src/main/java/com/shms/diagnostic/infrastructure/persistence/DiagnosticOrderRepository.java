package com.shms.diagnostic.infrastructure.persistence;

import com.shms.diagnostic.domain.model.DiagnosticOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface DiagnosticOrderRepository extends JpaRepository<DiagnosticOrder, UUID> {
    boolean existsByServiceRequestId(UUID serviceRequestId);
}
