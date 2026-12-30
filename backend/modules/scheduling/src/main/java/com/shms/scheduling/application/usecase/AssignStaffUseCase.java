package com.shms.scheduling.application.usecase;

import com.shms.common.exception.ConflictException;
import com.shms.common.exception.ResourceNotFoundException;
import com.shms.scheduling.domain.exception.SchedulingErrorCode;
import com.shms.scheduling.domain.model.StaffAssignment;
import com.shms.scheduling.infrastructure.persistence.StaffAssignmentRepository;
import com.shms.scheduling.infrastructure.persistence.WorkingShiftRepository;
import com.shms.scheduling.presentation.request.AssignStaffRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

/**
 * Use case for assigning a staff member (doctor, nurse, tech, etc.) to a working shift.
 */
@Service
@RequiredArgsConstructor
public class AssignStaffUseCase {

    private final WorkingShiftRepository shiftRepository;
    private final StaffAssignmentRepository assignmentRepository;

    @Transactional
    public StaffAssignment execute(UUID shiftId, AssignStaffRequest request) {
        if (!shiftRepository.existsById(shiftId)) {
            throw new ResourceNotFoundException(SchedulingErrorCode.SHIFT_NOT_FOUND);
        }
        if (assignmentRepository.existsByShiftIdAndStaffId(shiftId, request.getStaffId())) {
            throw new ConflictException(SchedulingErrorCode.STAFF_ALREADY_ASSIGNED);
        }

        StaffAssignment assignment = StaffAssignment.builder()
                .id(UUID.randomUUID())
                .shiftId(shiftId)
                .staffId(request.getStaffId())
                .assignedRole(request.getAssignedRole().trim().toUpperCase())
                .status("ASSIGNED")
                .createdAt(Instant.now())
                .build();

        return assignmentRepository.save(assignment);
    }
}
