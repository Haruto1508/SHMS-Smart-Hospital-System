package com.shms.patient.infrastructure.persistence;

import com.shms.patient.domain.model.PatientIdentifier;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/**
 * Spring Data repository for {@link PatientIdentifier}.
 */
public interface PatientIdentifierRepository extends JpaRepository<PatientIdentifier, UUID> {

    boolean existsByIdentifierTypeAndIdentifierValue(String identifierType, String identifierValue);
}
