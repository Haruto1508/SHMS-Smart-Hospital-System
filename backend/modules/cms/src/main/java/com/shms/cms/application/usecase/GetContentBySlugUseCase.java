package com.shms.cms.application.usecase;

import com.shms.cms.domain.exception.CmsErrorCode;
import com.shms.cms.domain.model.CmsContent;
import com.shms.cms.infrastructure.persistence.CmsContentRepository;
import com.shms.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetContentBySlugUseCase {

    private final CmsContentRepository contentRepository;

    @Transactional(readOnly = true)
    public CmsContent execute(String slug) {
        return contentRepository.findBySlugAndPublishedTrue(slug.trim().toLowerCase())
                .orElseThrow(() -> new ResourceNotFoundException(CmsErrorCode.NOT_FOUND));
    }
}
