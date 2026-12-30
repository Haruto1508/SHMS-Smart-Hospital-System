package com.shms.organization.presentation.controller;

import com.shms.common.i18n.MessageResolver;
import com.shms.common.response.ApiResponse;
import com.shms.common.response.PageResponse;
import com.shms.organization.application.usecase.ListDepartmentsUseCase;
import com.shms.organization.application.usecase.ListServiceCatalogUseCase;
import com.shms.organization.domain.model.Department;
import com.shms.organization.domain.model.ServiceCatalogItem;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Public read-only catalog endpoints consumed by Public Website, Patient Portal, and Staff apps.
 */
@RestController
@RequestMapping("/api/v1/public/org")
@RequiredArgsConstructor
public class PublicOrganizationController {

    private final ListDepartmentsUseCase listDepartmentsUseCase;
    private final ListServiceCatalogUseCase listServiceCatalogUseCase;
    private final MessageResolver messageResolver;

    @GetMapping("/departments")
    public ResponseEntity<ApiResponse<PageResponse<Department>>> listDepartments(Pageable pageable) {
        PageResponse<Department> data = listDepartmentsUseCase.execute(pageable);
        String message = messageResolver.resolve("org.department.list");
        return ResponseEntity.ok(ApiResponse.ok(HttpStatus.OK.value(), message, data));
    }

    @GetMapping("/services")
    public ResponseEntity<ApiResponse<PageResponse<ServiceCatalogItem>>> listServices(Pageable pageable) {
        PageResponse<ServiceCatalogItem> data = listServiceCatalogUseCase.execute(pageable);
        String message = messageResolver.resolve("org.service.list");
        return ResponseEntity.ok(ApiResponse.ok(HttpStatus.OK.value(), message, data));
    }
}
