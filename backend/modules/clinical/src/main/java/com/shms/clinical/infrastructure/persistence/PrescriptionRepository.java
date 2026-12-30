package com.shms.clinical.infrastructure.persistence;

import com.shms.clinical.domain.model.Prescription;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PrescriptionRepository extends JpaRepository<Prescription, UUID> {
}
