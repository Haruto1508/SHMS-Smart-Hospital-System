package com.shms.cms.application.usecase;

import com.shms.cms.domain.exception.CmsErrorCode;
import com.shms.cms.domain.model.CmsContent;
import com.shms.cms.infrastructure.persistence.CmsContentRepository;
import com.shms.common.exception.ConflictException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CreateCmsContentUseCase {

    private final CmsContentRepository contentRepository;

    @Transactional
    public CmsContent execute(String contentType, String slug, String title, String body) {
        String normalizedSlug = slug.trim().toLowerCase();
        if (contentRepository.existsBySlug(normalizedSlug)) {
            throw new ConflictException(CmsErrorCode.DUPLICATE_SLUG);
        }
        return contentRepository.save(CmsContent.builder()
                .id(UUID.randomUUID())
                .contentType(contentType.trim().toUpperCase())
                .slug(normalizedSlug)
                .title(title.trim())
                .body(body)
                .published(false)
                .createdAt(Instant.now())
                .build());
    }
}
