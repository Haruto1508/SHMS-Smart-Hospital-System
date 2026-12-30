package com.shms.patient.application.usecase;

import com.shms.common.response.PageResponse;
import com.shms.common.util.PaginationUtils;
import com.shms.patient.domain.model.Patient;
import com.shms.patient.infrastructure.persistence.PatientRepository;
import com.shms.patient.presentation.response.PatientResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Use case for searching patient profiles with server-side pagination.
 */
@Service
@RequiredArgsConstructor
public class SearchPatientsUseCase {

    private final PatientRepository patientRepository;

    @Transactional(readOnly = true)
    public PageResponse<PatientResponse> execute(String keyword, Pageable pageable) {
        String query = keyword == null ? null : keyword.trim();
        Page<Patient> page = patientRepository.searchByKeyword(query, pageable);
        return PaginationUtils.fromPage(page, PatientResponse::from);
    }
}
