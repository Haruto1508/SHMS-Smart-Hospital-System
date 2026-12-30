package com.shms.patient.presentation.controller;

import com.shms.common.response.ApiResponse;
import com.shms.common.response.FrontendMessageResponse;
import com.shms.common.response.PageResponse;
import com.shms.patient.application.usecase.AddGuardianUseCase;
import com.shms.patient.application.usecase.CreatePatientUseCase;
import com.shms.patient.application.usecase.GetPatientByIdUseCase;
import com.shms.patient.application.usecase.LinkPatientAccountUseCase;
import com.shms.patient.application.usecase.SearchPatientsUseCase;
import com.shms.patient.domain.i18n.PatientResponseMessageCode;
import com.shms.patient.presentation.request.AddGuardianRequest;
import com.shms.patient.presentation.request.CreatePatientRequest;
import com.shms.patient.presentation.request.LinkAccountRequest;
import com.shms.patient.presentation.response.PatientResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * REST controller exposing Patient Service endpoints.
 */
@RestController
@RequestMapping("/api/v1/patients")
@RequiredArgsConstructor
public class PatientController {

    private final CreatePatientUseCase createPatientUseCase;
    private final SearchPatientsUseCase searchPatientsUseCase;
    private final GetPatientByIdUseCase getPatientByIdUseCase;
    private final LinkPatientAccountUseCase linkPatientAccountUseCase;
    private final AddGuardianUseCase addGuardianUseCase;
    private final FrontendMessageResponse response;

    @PostMapping
    @PreAuthorize("hasAnyRole('RECEPTIONIST', 'ADMIN')")
    public ResponseEntity<ApiResponse<PatientResponse>> createPatient(
            @Valid @RequestBody CreatePatientRequest request) {
        return response.created(PatientResponseMessageCode.CREATED, createPatientUseCase.execute(request));
    }

    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('RECEPTIONIST', 'DOCTOR', 'NURSE', 'ADMIN')")
    public ResponseEntity<ApiResponse<PageResponse<PatientResponse>>> searchPatients(
            @RequestParam(required = false) String q,
            Pageable pageable) {
        return response.ok(PatientResponseMessageCode.LIST_RETRIEVED, searchPatientsUseCase.execute(q, pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('PATIENT', 'RECEPTIONIST', 'DOCTOR', 'NURSE', 'LAB_TECHNICIAN', 'RADIOLOGY_TECHNICIAN', 'DIAGNOSTIC_REVIEWER', 'PHARMACIST', 'ADMIN')")
    public ResponseEntity<ApiResponse<PatientResponse>> getPatient(@PathVariable UUID id) {
        return response.ok(PatientResponseMessageCode.FOUND, getPatientByIdUseCase.execute(id));
    }

    @PostMapping("/{id}/link-account")
    @PreAuthorize("hasAnyRole('RECEPTIONIST', 'PATIENT', 'ADMIN')")
    public ResponseEntity<ApiResponse<PatientResponse>> linkAccount(
            @PathVariable UUID id,
            @Valid @RequestBody LinkAccountRequest request) {
        return response.ok(PatientResponseMessageCode.ACCOUNT_LINKED, linkPatientAccountUseCase.execute(id, request));
    }

    @PostMapping("/{id}/guardians")
    @PreAuthorize("hasAnyRole('RECEPTIONIST', 'PATIENT')")
    public ResponseEntity<ApiResponse<UUID>> addGuardian(
            @PathVariable UUID id,
            @Valid @RequestBody AddGuardianRequest request) {
        return response.created(PatientResponseMessageCode.GUARDIAN_ADDED, addGuardianUseCase.execute(id, request));
    }
}
