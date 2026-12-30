package com.shms.hr.application.usecase;

import com.shms.common.response.PageResponse;
import com.shms.common.util.PaginationUtils;
import com.shms.hr.domain.model.LeaveRequest;
import com.shms.hr.infrastructure.persistence.LeaveRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ListLeaveRequestsUseCase {

    private final LeaveRequestRepository leaveRepository;

    @Transactional(readOnly = true)
    public PageResponse<LeaveRequest> execute(UUID staffId, Pageable pageable) {
        return PaginationUtils.fromPage(
                leaveRepository.findByStaffIdOrderByCreatedAtDesc(staffId, pageable), l -> l);
    }
}
