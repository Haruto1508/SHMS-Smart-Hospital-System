package com.shms.clinical.application.usecase;

import com.shms.clinical.domain.exception.ClinicalErrorCode;
import com.shms.clinical.domain.model.Encounter;
import com.shms.clinical.infrastructure.persistence.EncounterRepository;
import com.shms.common.exception.ConflictException;
import com.shms.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

/**
 * Completes an active encounter with final diagnosis and treatment plan.
 */
@Service
@RequiredArgsConstructor
public class CompleteEncounterUseCase {

    private final EncounterRepository encounterRepository;

    @Transactional
    public Encounter execute(UUID encounterId, String finalDiagnosis, String treatmentPlan) {
        Encounter encounter = encounterRepository.findById(encounterId)
                .orElseThrow(() -> new ResourceNotFoundException(ClinicalErrorCode.ENCOUNTER_NOT_FOUND));
        if (!"IN_PROGRESS".equals(encounter.getStatus()) && !"READY_FOR_REVIEW".equals(encounter.getStatus())) {
            throw new ConflictException(ClinicalErrorCode.ENCOUNTER_INVALID_STATE);
        }
        encounter.setFinalDiagnosis(finalDiagnosis);
        encounter.setTreatmentPlan(treatmentPlan);
        encounter.setStatus("COMPLETED");
        encounter.setCompletedAt(Instant.now());
        return encounterRepository.save(encounter);
    }
}
