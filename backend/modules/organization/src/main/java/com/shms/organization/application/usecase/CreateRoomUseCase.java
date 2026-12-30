package com.shms.organization.application.usecase;

import com.shms.common.exception.ConflictException;
import com.shms.organization.domain.exception.OrganizationErrorCode;
import com.shms.organization.domain.model.Room;
import com.shms.organization.infrastructure.persistence.RoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CreateRoomUseCase {

    private final RoomRepository roomRepository;

    @Transactional
    public Room execute(UUID departmentId, String roomNumber, String roomType, String floor) {
        String code = roomNumber.trim().toUpperCase();
        if (roomRepository.existsByRoomNumber(code)) {
            throw new ConflictException(OrganizationErrorCode.DUPLICATE_CODE);
        }
        return roomRepository.save(Room.builder()
                .id(UUID.randomUUID())
                .departmentId(departmentId)
                .roomNumber(code)
                .roomType(roomType.trim().toUpperCase())
                .floor(floor)
                .status("AVAILABLE")
                .createdAt(Instant.now())
                .build());
    }
}
