package com.shms.reception.infrastructure.persistence;

import com.shms.reception.domain.model.QueueTicket;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

public interface QueueTicketRepository extends JpaRepository<QueueTicket, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT q FROM QueueTicket q WHERE q.id = :id")
    Optional<QueueTicket> findByIdForUpdate(@Param("id") UUID id);

    long countByDepartmentId(UUID departmentId);

    Page<QueueTicket> findByDepartmentIdAndStatusInOrderByPriorityDescCreatedAtAsc(
            UUID departmentId, Collection<String> statuses, Pageable pageable);

    Page<QueueTicket> findByDepartmentIdOrderByPriorityDescCreatedAtAsc(UUID departmentId, Pageable pageable);
}
