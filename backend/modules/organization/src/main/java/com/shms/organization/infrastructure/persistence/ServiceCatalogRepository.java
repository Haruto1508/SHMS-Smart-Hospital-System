package com.shms.organization.infrastructure.persistence;

import com.shms.organization.domain.model.ServiceCatalogItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ServiceCatalogRepository extends JpaRepository<ServiceCatalogItem, UUID> {
    Page<ServiceCatalogItem> findByActiveTrue(Pageable pageable);
}
