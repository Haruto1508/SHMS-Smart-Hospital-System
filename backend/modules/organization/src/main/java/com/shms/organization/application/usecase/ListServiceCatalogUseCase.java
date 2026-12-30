package com.shms.organization.application.usecase;

import com.shms.common.response.PageResponse;
import com.shms.common.util.PaginationUtils;
import com.shms.organization.domain.model.ServiceCatalogItem;
import com.shms.organization.infrastructure.persistence.ServiceCatalogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Use case for listing active hospital services and reference pricing.
 */
@Service
@RequiredArgsConstructor
public class ListServiceCatalogUseCase {

    private final ServiceCatalogRepository serviceCatalogRepository;

    @Transactional(readOnly = true)
    public PageResponse<ServiceCatalogItem> execute(Pageable pageable) {
        return PaginationUtils.fromPage(serviceCatalogRepository.findByActiveTrue(pageable), s -> s);
    }
}
