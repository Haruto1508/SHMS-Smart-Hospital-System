package com.shms.clinical.presentation.controller;

import com.shms.clinical.application.usecase.CompleteEncounterUseCase;
import com.shms.clinical.application.usecase.CreatePatientVisitUseCase;
import com.shms.clinical.application.usecase.CreateServiceRequestUseCase;
import com.shms.clinical.application.usecase.RecordVitalSignsUseCase;
import com.shms.clinical.application.usecase.SignPrescriptionUseCase;
import com.shms.clinical.application.usecase.StartEncounterUseCase;
import com.shms.clinical.domain.i18n.ClinicalResponseMessageCode;
import com.shms.clinical.domain.model.Encounter;
import com.shms.clinical.domain.model.PatientVisit;
import com.shms.clinical.domain.model.Prescription;
import com.shms.clinical.domain.model.ServiceRequest;
import com.shms.clinical.domain.model.VitalSigns;
import com.shms.clinical.infrastructure.persistence.EncounterRepository;
import com.shms.clinical.infrastructure.persistence.PatientVisitRepository;
import com.shms.clinical.infrastructure.persistence.PrescriptionRepository;
import com.shms.common.response.ApiResponse;
import com.shms.common.response.FrontendMessageResponse;
import com.shms.common.response.PageResponse;
import com.shms.common.util.PaginationUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Command-oriented REST controller for core clinical visits, encounters, vitals, orders, and prescriptions.
 */
@RestController
@RequestMapping("/api/v1/clinical")
@RequiredArgsConstructor
public class ClinicalController {

    private final CreatePatientVisitUseCase createVisitUseCase;
    private final StartEncounterUseCase startEncounterUseCase;
    private final CompleteEncounterUseCase completeEncounterUseCase;
    private final RecordVitalSignsUseCase recordVitalsUseCase;
    private final CreateServiceRequestUseCase createServiceRequestUseCase;
    private final SignPrescriptionUseCase signPrescriptionUseCase;
    private final PatientVisitRepository visitRepository;
    private final EncounterRepository encounterRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final FrontendMessageResponse response;

    @GetMapping("/visits")
    @PreAuthorize("hasAnyRole('RECEPTIONIST', 'DOCTOR', 'NURSE', 'ADMIN')")
    public ResponseEntity<ApiResponse<PageResponse<PatientVisit>>> listVisits(Pageable pageable) {
        return response.ok(ClinicalResponseMessageCode.VISIT_CREATED,
                PaginationUtils.fromPage(visitRepository.findAll(pageable), v -> v));
    }

    @GetMapping("/encounters")
    @PreAuthorize("hasAnyRole('DOCTOR', 'NURSE', 'ADMIN')")
    public ResponseEntity<ApiResponse<PageResponse<Encounter>>> listEncounters(Pageable pageable) {
        return response.ok(ClinicalResponseMessageCode.ENCOUNTER_STARTED,
                PaginationUtils.fromPage(encounterRepository.findAll(pageable), e -> e));
    }

    @GetMapping("/prescriptions")
    @PreAuthorize("hasAnyRole('DOCTOR', 'PHARMACIST', 'PATIENT', 'ADMIN')")
    public ResponseEntity<ApiResponse<PageResponse<Prescription>>> listPrescriptions(Pageable pageable) {
        return response.ok(ClinicalResponseMessageCode.PRESCRIPTION_DRAFTED,
                PaginationUtils.fromPage(prescriptionRepository.findAll(pageable), p -> p));
    }

    @PostMapping("/visits")
    @PreAuthorize("hasAnyRole('RECEPTIONIST', 'SYSTEM', 'ADMIN')")
    public ResponseEntity<ApiResponse<PatientVisit>> createVisit(
            @RequestParam UUID patientId,
            @RequestParam(required = false) UUID appointmentId,
            @RequestParam(required = false) String source) {
        return response.created(ClinicalResponseMessageCode.VISIT_CREATED,
                createVisitUseCase.execute(patientId, appointmentId, source));
    }

    @PostMapping("/encounters/{id}/start")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<ApiResponse<Encounter>> startEncounter(@PathVariable UUID id) {
        return response.ok(ClinicalResponseMessageCode.ENCOUNTER_STARTED, startEncounterUseCase.execute(id));
    }

    @PostMapping("/encounters/{id}/complete")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<ApiResponse<Encounter>> completeEncounter(
            @PathVariable UUID id,
            @RequestParam String finalDiagnosis,
            @RequestParam(required = false) String treatmentPlan) {
        return response.ok(ClinicalResponseMessageCode.ENCOUNTER_COMPLETED,
                completeEncounterUseCase.execute(id, finalDiagnosis, treatmentPlan));
    }

    @PostMapping("/encounters/{id}/vitals")
    @PreAuthorize("hasAnyRole('NURSE', 'DOCTOR')")
    public ResponseEntity<ApiResponse<VitalSigns>> recordVitals(
            @PathVariable UUID id,
            @RequestParam UUID recordedBy,
            @RequestParam(required = false) BigDecimal heightCm,
            @RequestParam(required = false) BigDecimal weightKg,
            @RequestParam(required = false) BigDecimal temperatureC,
            @RequestParam(required = false) String bloodPressure,
            @RequestParam(required = false) Integer heartRateBpm) {
        return response.created(ClinicalResponseMessageCode.VITALS_RECORDED,
                recordVitalsUseCase.execute(id, recordedBy, heightCm, weightKg, temperatureC, bloodPressure, heartRateBpm));
    }

    @PostMapping("/encounters/{id}/service-requests")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<ApiResponse<ServiceRequest>> createServiceRequest(
            @PathVariable UUID id,
            @RequestParam UUID serviceId,
            @RequestParam UUID departmentId,
            @RequestParam UUID doctorId,
            @RequestParam(required = false) String reason,
            @RequestParam(required = false) String paymentPolicy,
            @RequestParam(defaultValue = "true") boolean requiredFlag) {
        return response.created(ClinicalResponseMessageCode.SERVICE_REQUEST_CREATED,
                createServiceRequestUseCase.execute(id, serviceId, departmentId, doctorId, reason, paymentPolicy, requiredFlag));
    }

    @PostMapping("/prescriptions/{id}/sign")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<ApiResponse<Prescription>> signPrescription(@PathVariable UUID id) {
        return response.ok(ClinicalResponseMessageCode.PRESCRIPTION_SIGNED, signPrescriptionUseCase.execute(id));
    }
}
