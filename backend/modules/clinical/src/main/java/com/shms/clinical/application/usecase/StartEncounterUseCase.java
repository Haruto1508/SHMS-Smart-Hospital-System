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
 * Transitions a WAITING encounter into IN_PROGRESS when a doctor begins consultation.
 */
@Service
@RequiredArgsConstructor
public class StartEncounterUseCase {

    private final EncounterRepository encounterRepository;

    @Transactional
    public Encounter execute(UUID encounterId) {
        Encounter encounter = encounterRepository.findById(encounterId)
                .orElseThrow(() -> new ResourceNotFoundException(ClinicalErrorCode.ENCOUNTER_NOT_FOUND));

        if (!"WAITING".equals(encounter.getStatus())) {
            throw new ConflictException(ClinicalErrorCode.ENCOUNTER_INVALID_STATE);
        }

        encounter.setStatus("IN_PROGRESS");
        encounter.setStartedAt(Instant.now());
        return encounterRepository.save(encounter);
    }
}
