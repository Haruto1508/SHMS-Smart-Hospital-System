package com.shms.patient.presentation.response;

import com.shms.patient.domain.model.Patient;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Public-facing DTO representing a patient profile.
 */
@Getter
@Builder
public class PatientResponse {

    private UUID id;
    private String mrn;
    private String fullName;
    private LocalDate dateOfBirth;
    private String gender;
    private String phone;
    private String email;
    private String address;
    private boolean identityVerified;
    private boolean accountLinked;
    private String status;

    public static PatientResponse from(Patient patient) {
        return PatientResponse.builder()
                .id(patient.getId())
                .mrn(patient.getMrn())
                .fullName(patient.getFullName())
                .dateOfBirth(patient.getDateOfBirth())
                .gender(patient.getGender())
                .phone(patient.getPhone())
                .email(patient.getEmail())
                .address(patient.getAddress())
                .identityVerified(patient.isIdentityVerified())
                .accountLinked(patient.getKeycloakUserId() != null)
                .status(patient.getStatus())
                .build();
    }
}
