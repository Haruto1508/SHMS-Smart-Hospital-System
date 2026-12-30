package com.shms.hr.application.usecase;

import com.shms.common.exception.BaseBusinessException;
import com.shms.hr.domain.exception.HrErrorCode;
import com.shms.hr.domain.model.LeaveRequest;
import com.shms.hr.infrastructure.persistence.LeaveRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Submits a staff leave request after validating the date range.
 */
@Service
@RequiredArgsConstructor
public class SubmitLeaveRequestUseCase {

    private final LeaveRequestRepository leaveRepository;

    @Transactional
    public LeaveRequest execute(UUID staffId, LocalDate startDate, LocalDate endDate, String reason) {
        if (endDate.isBefore(startDate)) {
            throw new BaseBusinessException(HrErrorCode.INVALID_DATES);
        }
        return leaveRepository.save(LeaveRequest.builder()
                .id(UUID.randomUUID())
                .staffId(staffId)
                .startDate(startDate)
                .endDate(endDate)
                .reason(reason)
                .status("PENDING")
                .createdAt(Instant.now())
                .build());
    }
}
