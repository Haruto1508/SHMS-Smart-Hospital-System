package com.shms.hr.infrastructure.persistence;

import com.shms.hr.domain.model.LeaveRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, UUID> {
    Page<LeaveRequest> findByStaffIdOrderByCreatedAtDesc(UUID staffId, Pageable pageable);
}
