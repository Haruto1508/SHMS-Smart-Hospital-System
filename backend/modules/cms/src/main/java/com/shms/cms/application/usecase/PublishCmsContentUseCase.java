package com.shms.cms.application.usecase;

import com.shms.cms.domain.exception.CmsErrorCode;
import com.shms.cms.domain.model.CmsContent;
import com.shms.cms.infrastructure.persistence.CmsContentRepository;
import com.shms.common.exception.ConflictException;
import com.shms.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PublishCmsContentUseCase {

    private final CmsContentRepository contentRepository;

    @Transactional
    public CmsContent execute(UUID contentId) {
        CmsContent content = contentRepository.findById(contentId)
                .orElseThrow(() -> new ResourceNotFoundException(CmsErrorCode.NOT_FOUND));
        if (content.isPublished()) {
            throw new ConflictException(CmsErrorCode.ALREADY_PUBLISHED);
        }
        content.setPublished(true);
        content.setPublishedAt(Instant.now());
        return contentRepository.save(content);
    }
}
