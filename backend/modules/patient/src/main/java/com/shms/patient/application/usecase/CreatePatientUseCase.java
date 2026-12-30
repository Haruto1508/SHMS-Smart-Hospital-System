package com.shms.patient.application.usecase;

import com.shms.common.exception.ConflictException;
import com.shms.patient.application.util.PatientIdentifierUtils;
import com.shms.patient.domain.exception.PatientErrorCode;
import com.shms.patient.domain.model.Patient;
import com.shms.patient.domain.model.PatientIdentifier;
import com.shms.patient.infrastructure.persistence.PatientIdentifierRepository;
import com.shms.patient.infrastructure.persistence.PatientRepository;
import com.shms.patient.presentation.request.CreatePatientRequest;
import com.shms.patient.presentation.response.PatientResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Use case for creating a new patient profile with duplicate checks.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CreatePatientUseCase {

    private final PatientRepository patientRepository;
    private final PatientIdentifierRepository identifierRepository;

    @Transactional
    public PatientResponse execute(CreatePatientRequest request) {
        String normalizedName = PatientIdentifierUtils.normalizeName(request.getFullName());
        String normalizedPhone = PatientIdentifierUtils.normalizePhone(request.getPhone());
        String normalizedEmail = PatientIdentifierUtils.normalizeEmail(request.getEmail());

        validateNoDuplicates(normalizedName, normalizedPhone, request);

        Instant now = Instant.now();
        Patient patient = Patient.builder()
                .id(UUID.randomUUID())
                .mrn(PatientIdentifierUtils.generateMrn(LocalDate.now()))
                .fullName(normalizedName)
                .dateOfBirth(request.getDateOfBirth())
                .gender(request.getGender().trim().toUpperCase())
                .phone(normalizedPhone)
                .email(normalizedEmail)
                .address(request.getAddress())
                .emergencyContactName(request.getEmergencyContactName())
                .emergencyContactPhone(PatientIdentifierUtils.normalizePhone(request.getEmergencyContactPhone()))
                .identityVerified(false)
                .status("ACTIVE")
                .createdAt(now)
                .updatedAt(now)
                .build();

        Patient saved = patientRepository.save(patient);
        saveOptionalIdentifier(saved.getId(), request, now);

        log.info("Created patient profile with MRN={}", saved.getMrn());
        return PatientResponse.from(saved);
    }

    private void validateNoDuplicates(String name, String phone, CreatePatientRequest request) {
        if (phone != null && patientRepository.existsByFullNameIgnoreCaseAndDateOfBirthAndPhone(
                name, request.getDateOfBirth(), phone)) {
            throw new ConflictException(PatientErrorCode.DUPLICATE_PROFILE);
        }
        if (hasIdentifier(request) && identifierRepository.existsByIdentifierTypeAndIdentifierValue(
                request.getIdentifierType().trim().toUpperCase(),
                request.getIdentifierValue().trim())) {
            throw new ConflictException(PatientErrorCode.DUPLICATE_IDENTIFIER);
        }
    }

    private void saveOptionalIdentifier(UUID patientId, CreatePatientRequest request, Instant now) {
        if (!hasIdentifier(request)) {
            return;
        }
        PatientIdentifier identifier = PatientIdentifier.builder()
                .id(UUID.randomUUID())
                .patientId(patientId)
                .identifierType(request.getIdentifierType().trim().toUpperCase())
                .identifierValue(request.getIdentifierValue().trim())
                .createdAt(now)
                .build();
        identifierRepository.save(identifier);
    }

    private boolean hasIdentifier(CreatePatientRequest request) {
        return request.getIdentifierType() != null && !request.getIdentifierType().isBlank()
                && request.getIdentifierValue() != null && !request.getIdentifierValue().isBlank();
    }
}
