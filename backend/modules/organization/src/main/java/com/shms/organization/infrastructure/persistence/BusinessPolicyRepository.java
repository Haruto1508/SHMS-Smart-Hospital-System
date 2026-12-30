package com.shms.organization.infrastructure.persistence;

import com.shms.organization.domain.model.BusinessPolicy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface BusinessPolicyRepository extends JpaRepository<BusinessPolicy, UUID> {
    Page<BusinessPolicy> findByPolicyKeyContainingIgnoreCase(String key, Pageable pageable);
}
