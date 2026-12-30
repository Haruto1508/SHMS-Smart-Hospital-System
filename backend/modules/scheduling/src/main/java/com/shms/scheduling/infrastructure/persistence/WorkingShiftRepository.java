package com.shms.scheduling.infrastructure.persistence;

import com.shms.scheduling.domain.model.WorkingShift;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface WorkingShiftRepository extends JpaRepository<WorkingShift, UUID> {
    List<WorkingShift> findByRoomIdAndShiftDateAndStatusNot(UUID roomId, LocalDate shiftDate, String status);
    Page<WorkingShift> findByDepartmentIdAndShiftDateAndStatus(UUID departmentId, LocalDate shiftDate, String status, Pageable pageable);
}
