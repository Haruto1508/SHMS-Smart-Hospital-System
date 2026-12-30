package com.shms.scheduling.application.usecase;

import com.shms.common.exception.ConflictException;
import com.shms.common.exception.ResourceNotFoundException;
import com.shms.scheduling.domain.exception.SchedulingErrorCode;
import com.shms.scheduling.domain.model.WorkingShift;
import com.shms.scheduling.infrastructure.persistence.WorkingShiftRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

/**
 * Use case for publishing a DRAFT working shift so appointments can reference it.
 */
@Service
@RequiredArgsConstructor
public class PublishShiftUseCase {

    private final WorkingShiftRepository shiftRepository;

    @Transactional
    public WorkingShift execute(UUID shiftId) {
        WorkingShift shift = shiftRepository.findById(shiftId)
                .orElseThrow(() -> new ResourceNotFoundException(SchedulingErrorCode.SHIFT_NOT_FOUND));

        if (!"DRAFT".equals(shift.getStatus())) {
            throw new ConflictException(SchedulingErrorCode.INVALID_STATE);
        }

        shift.setStatus("PUBLISHED");
        shift.setUpdatedAt(Instant.now());
        return shiftRepository.save(shift);
    }
}
