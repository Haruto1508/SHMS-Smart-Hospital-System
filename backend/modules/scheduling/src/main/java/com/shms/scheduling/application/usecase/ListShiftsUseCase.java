package com.shms.scheduling.application.usecase;

import com.shms.common.response.PageResponse;
import com.shms.common.util.PaginationUtils;
import com.shms.scheduling.domain.model.WorkingShift;
import com.shms.scheduling.infrastructure.persistence.WorkingShiftRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Lists all working shifts with pagination for coordinator management views.
 */
@Service
@RequiredArgsConstructor
public class ListShiftsUseCase {

    private final WorkingShiftRepository shiftRepository;

    @Transactional(readOnly = true)
    public PageResponse<WorkingShift> execute(Pageable pageable) {
        return PaginationUtils.fromPage(shiftRepository.findAll(pageable), s -> s);
    }
}
