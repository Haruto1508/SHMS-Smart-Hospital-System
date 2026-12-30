package com.shms.patient.presentation.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Request payload for creating a new patient profile (with or without an account).
 */
@Getter
@Setter
public class CreatePatientRequest {

    @NotBlank
    private String fullName;

    @NotNull
    @Past
    private LocalDate dateOfBirth;

    @NotBlank
    private String gender;

    private String phone;

    @Email
    private String email;

    private String address;
    private String emergencyContactName;
    private String emergencyContactPhone;
    private String identifierType;
    private String identifierValue;
}
