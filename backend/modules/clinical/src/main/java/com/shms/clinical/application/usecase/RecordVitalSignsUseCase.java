package com.shms.clinical.application.usecase;

import com.shms.clinical.domain.exception.ClinicalErrorCode;
import com.shms.clinical.domain.model.VitalSigns;
import com.shms.clinical.infrastructure.persistence.EncounterRepository;
import com.shms.clinical.infrastructure.persistence.VitalSignsRepository;
import com.shms.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RecordVitalSignsUseCase {

    private final EncounterRepository encounterRepository;
    private final VitalSignsRepository vitalSignsRepository;

    @Transactional
    public VitalSigns execute(UUID encounterId, UUID recordedBy, BigDecimal heightCm, BigDecimal weightKg,
                              BigDecimal temperatureC, String bloodPressure, Integer heartRateBpm) {
        if (!encounterRepository.existsById(encounterId)) {
            throw new ResourceNotFoundException(ClinicalErrorCode.ENCOUNTER_NOT_FOUND);
        }
        return vitalSignsRepository.save(VitalSigns.builder()
                .id(UUID.randomUUID())
                .encounterId(encounterId)
                .recordedBy(recordedBy)
                .heightCm(heightCm)
                .weightKg(weightKg)
                .temperatureC(temperatureC)
                .bloodPressure(bloodPressure)
                .heartRateBpm(heartRateBpm)
                .recordedAt(Instant.now())
                .build());
    }
}
