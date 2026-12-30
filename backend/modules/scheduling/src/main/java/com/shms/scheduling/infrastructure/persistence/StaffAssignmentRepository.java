package com.shms.scheduling.infrastructure.persistence;

import com.shms.scheduling.domain.model.StaffAssignment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface StaffAssignmentRepository extends JpaRepository<StaffAssignment, UUID> {
    boolean existsByShiftIdAndStaffId(UUID shiftId, UUID staffId);
    Optional<StaffAssignment> findByShiftIdAndStaffId(UUID shiftId, UUID staffId);
}
