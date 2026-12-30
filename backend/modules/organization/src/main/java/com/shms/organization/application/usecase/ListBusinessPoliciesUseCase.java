package com.shms.organization.application.usecase;

import com.shms.common.response.PageResponse;
import com.shms.common.util.PaginationUtils;
import com.shms.organization.domain.model.BusinessPolicy;
import com.shms.organization.infrastructure.persistence.BusinessPolicyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ListBusinessPoliciesUseCase {

    private final BusinessPolicyRepository policyRepository;

    @Transactional(readOnly = true)
    public PageResponse<BusinessPolicy> execute(String keyFilter, Pageable pageable) {
        String key = keyFilter == null ? "" : keyFilter.trim();
        return PaginationUtils.fromPage(
                policyRepository.findByPolicyKeyContainingIgnoreCase(key, pageable), p -> p);
    }
}
