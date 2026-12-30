package com.shms.appointment.application.usecase;

import com.shms.common.response.PageResponse;
import com.shms.common.util.PaginationUtils;
import com.shms.appointment.domain.model.AppointmentSlot;
import com.shms.appointment.infrastructure.persistence.AppointmentSlotRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

/**
 * Use case for listing open appointment slots within a date window.
 */
@Service
@RequiredArgsConstructor
public class ListAvailableSlotsUseCase {

    private final AppointmentSlotRepository slotRepository;

    @Transactional(readOnly = true)
    public PageResponse<AppointmentSlot> execute(UUID departmentId, Instant from, Instant to, Pageable pageable) {
        return PaginationUtils.fromPage(
                slotRepository.findByDepartmentIdAndStartAtBetweenAndStatus(departmentId, from, to, "OPEN", pageable),
                s -> s);
    }
}
