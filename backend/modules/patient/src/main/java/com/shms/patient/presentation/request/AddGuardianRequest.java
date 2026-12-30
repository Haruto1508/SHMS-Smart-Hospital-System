package com.shms.patient.presentation.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Request payload to register an authorized relative or guardian for a patient.
 */
@Getter
@Setter
public class AddGuardianRequest {

    @NotNull
    private UUID guardianPatientId;

    @NotBlank
    private String relationship;

    private String accessScope;
    private LocalDate validUntil;
}
