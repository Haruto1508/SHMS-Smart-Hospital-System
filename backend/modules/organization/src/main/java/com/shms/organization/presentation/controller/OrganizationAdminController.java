package com.shms.organization.presentation.controller;

import com.shms.common.i18n.MessageResolver;
import com.shms.common.response.ApiResponse;
import com.shms.common.response.PageResponse;
import com.shms.organization.application.usecase.CreateRoomUseCase;
import com.shms.organization.application.usecase.ListBusinessPoliciesUseCase;
import com.shms.organization.domain.model.BusinessPolicy;
import com.shms.organization.domain.model.Room;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * Admin management endpoints for hospital rooms and configurable business policies.
 */
@RestController
@RequestMapping("/api/v1/org")
@RequiredArgsConstructor
public class OrganizationAdminController {

    private final CreateRoomUseCase createRoomUseCase;
    private final ListBusinessPoliciesUseCase listPoliciesUseCase;
    private final MessageResolver messageResolver;

    @PostMapping("/rooms")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Room>> createRoom(
            @RequestParam UUID departmentId,
            @RequestParam String roomNumber,
            @RequestParam String roomType,
            @RequestParam(required = false) String floor) {
        Room data = createRoomUseCase.execute(departmentId, roomNumber, roomType, floor);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(HttpStatus.CREATED.value(), messageResolver.resolve("org.room.created"), data));
    }

    @GetMapping("/policies")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF_COORDINATOR', 'DEPARTMENT_MANAGER')")
    public ResponseEntity<ApiResponse<PageResponse<BusinessPolicy>>> listPolicies(
            @RequestParam(required = false) String key, Pageable pageable) {
        PageResponse<BusinessPolicy> data = listPoliciesUseCase.execute(key, pageable);
        return ResponseEntity.ok(ApiResponse.ok(HttpStatus.OK.value(), messageResolver.resolve("org.policy.list"), data));
    }
}
