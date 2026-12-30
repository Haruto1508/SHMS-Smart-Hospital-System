package com.shms.diagnostic.infrastructure.persistence;

import com.shms.diagnostic.domain.model.DiagnosticResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface DiagnosticResultRepository extends JpaRepository<DiagnosticResult, UUID> {
}
