package com.shms.scheduling.application.usecase;

import com.shms.common.response.PageResponse;
import com.shms.common.util.PaginationUtils;
import com.shms.scheduling.domain.model.WorkingShift;
import com.shms.scheduling.infrastructure.persistence.WorkingShiftRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Use case for querying published working shifts (availability) by department and date.
 */
@Service
@RequiredArgsConstructor
public class QueryAvailabilityUseCase {

    private final WorkingShiftRepository shiftRepository;

    @Transactional(readOnly = true)
    public PageResponse<WorkingShift> execute(UUID departmentId, LocalDate shiftDate, Pageable pageable) {
        return PaginationUtils.fromPage(
                shiftRepository.findByDepartmentIdAndShiftDateAndStatus(departmentId, shiftDate, "PUBLISHED", pageable),
                s -> s);
    }
}
