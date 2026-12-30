package com.shms.clinical.application.usecase;

import com.shms.clinical.domain.exception.ClinicalErrorCode;
import com.shms.clinical.domain.model.Encounter;
import com.shms.clinical.domain.model.ServiceRequest;
import com.shms.clinical.infrastructure.persistence.EncounterRepository;
import com.shms.clinical.infrastructure.persistence.ServiceRequestRepository;
import com.shms.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CreateServiceRequestUseCase {

    private final EncounterRepository encounterRepository;
    private final ServiceRequestRepository serviceRequestRepository;

    @Transactional
    public ServiceRequest execute(UUID encounterId, UUID serviceId, UUID departmentId,
                                  UUID doctorId, String reason, String paymentPolicy, boolean requiredFlag) {
        Encounter encounter = encounterRepository.findById(encounterId)
                .orElseThrow(() -> new ResourceNotFoundException(ClinicalErrorCode.ENCOUNTER_NOT_FOUND));

        return serviceRequestRepository.save(ServiceRequest.builder()
                .id(UUID.randomUUID())
                .encounterId(encounter.getId())
                .visitId(encounter.getVisitId())
                .serviceId(serviceId)
                .departmentId(departmentId)
                .orderingDoctorId(doctorId)
                .clinicalReason(reason)
                .priority("NORMAL")
                .requiredFlag(requiredFlag)
                .paymentPolicy(paymentPolicy == null ? "PREPAY" : paymentPolicy.trim().toUpperCase())
                .status("REQUESTED")
                .createdAt(Instant.now())
                .build());
    }
}
