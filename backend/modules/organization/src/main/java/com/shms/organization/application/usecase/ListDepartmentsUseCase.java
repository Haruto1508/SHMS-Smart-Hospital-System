package com.shms.organization.application.usecase;

import com.shms.common.response.PageResponse;
import com.shms.common.util.PaginationUtils;
import com.shms.organization.domain.model.Department;
import com.shms.organization.infrastructure.persistence.DepartmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Use case for listing active hospital departments with pagination.
 */
@Service
@RequiredArgsConstructor
public class ListDepartmentsUseCase {

    private final DepartmentRepository departmentRepository;

    @Transactional(readOnly = true)
    public PageResponse<Department> execute(Pageable pageable) {
        return PaginationUtils.fromPage(departmentRepository.findByActiveTrue(pageable), d -> d);
    }
}
