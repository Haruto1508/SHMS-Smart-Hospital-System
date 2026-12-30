package com.shms.hr.application.usecase;

import com.shms.common.exception.ConflictException;
import com.shms.common.exception.ResourceNotFoundException;
import com.shms.hr.domain.exception.HrErrorCode;
import com.shms.hr.domain.model.LeaveRequest;
import com.shms.hr.infrastructure.persistence.LeaveRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Approves a pending leave request by a department or HR manager.
 */
@Service
@RequiredArgsConstructor
public class ApproveLeaveRequestUseCase {

    private final LeaveRequestRepository leaveRepository;

    @Transactional
    public LeaveRequest execute(UUID requestId, UUID approverId) {
        LeaveRequest request = leaveRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException(HrErrorCode.NOT_FOUND));
        if (!"PENDING".equals(request.getStatus())) {
            throw new ConflictException(HrErrorCode.INVALID_STATE);
        }
        request.setStatus("APPROVED");
        request.setApprovedBy(approverId);
        return leaveRepository.save(request);
    }
}
