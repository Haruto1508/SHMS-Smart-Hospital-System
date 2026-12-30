package com.shms.scheduling.application.usecase;

import com.shms.common.exception.BaseBusinessException;
import com.shms.common.exception.ConflictException;
import com.shms.scheduling.application.util.ShiftConflictUtils;
import com.shms.scheduling.domain.exception.SchedulingErrorCode;
import com.shms.scheduling.domain.model.WorkingShift;
import com.shms.scheduling.infrastructure.persistence.WorkingShiftRepository;
import com.shms.scheduling.presentation.request.CreateShiftRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Use case for creating a draft working shift after validating room time conflicts.
 */
@Service
@RequiredArgsConstructor
public class CreateShiftUseCase {

    private final WorkingShiftRepository shiftRepository;

    @Transactional
    public WorkingShift execute(CreateShiftRequest request) {
        if (!ShiftConflictUtils.isValidTimeRange(request.getStartTime(), request.getEndTime())) {
            throw new BaseBusinessException(SchedulingErrorCode.INVALID_SHIFT_TIME);
        }

        List<WorkingShift> existing = shiftRepository.findByRoomIdAndShiftDateAndStatusNot(
                request.getRoomId(), request.getShiftDate(), "CANCELLED");

        boolean hasConflict = existing.stream().anyMatch(s ->
                ShiftConflictUtils.overlaps(request.getStartTime(), request.getEndTime(), s.getStartTime(), s.getEndTime()));

        if (hasConflict) {
            throw new ConflictException(SchedulingErrorCode.ROOM_CONFLICT);
        }

        Instant now = Instant.now();
        WorkingShift shift = WorkingShift.builder()
                .id(UUID.randomUUID())
                .departmentId(request.getDepartmentId())
                .roomId(request.getRoomId())
                .shiftDate(request.getShiftDate())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .status("DRAFT")
                .notes(request.getNotes())
                .createdAt(now)
                .updatedAt(now)
                .build();

        return shiftRepository.save(shift);
    }
}
