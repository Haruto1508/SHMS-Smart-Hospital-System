package com.shms.organization.infrastructure.persistence;

import com.shms.organization.domain.model.Room;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface RoomRepository extends JpaRepository<Room, UUID> {
    boolean existsByRoomNumber(String roomNumber);
    Page<Room> findByDepartmentId(UUID departmentId, Pageable pageable);
}
