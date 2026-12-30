package com.shms.scheduling.application.usecase;

import com.shms.common.exception.ResourceNotFoundException;
import com.shms.scheduling.domain.exception.SchedulingErrorCode;
import com.shms.scheduling.domain.model.StaffAssignment;
import com.shms.scheduling.infrastructure.persistence.StaffAssignmentRepository;
import com.shms.scheduling.presentation.request.ReportAbsenceRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Use case for recording unexpected staff absence on a shift for coordinator intervention.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReportDoctorAbsenceUseCase {

    private final StaffAssignmentRepository assignmentRepository;

    @Transactional
    public StaffAssignment execute(UUID shiftId, ReportAbsenceRequest request) {
        StaffAssignment assignment = assignmentRepository
                .findByShiftIdAndStaffId(shiftId, request.getStaffId())
                .orElseThrow(() -> new ResourceNotFoundException(SchedulingErrorCode.SHIFT_NOT_FOUND));

        assignment.setStatus("ABSENT");
        assignment.setAbsenceReason(request.getReason().trim());
        log.warn("Marked staff {} ABSENT for shift {}", request.getStaffId(), shiftId);
        return assignmentRepository.save(assignment);
    }
}
