package com.shms.cms.infrastructure.persistence;

import com.shms.cms.domain.model.CmsContent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CmsContentRepository extends JpaRepository<CmsContent, UUID> {
    boolean existsBySlug(String slug);
    Optional<CmsContent> findBySlugAndPublishedTrue(String slug);
    Page<CmsContent> findByPublishedTrueOrderByPublishedAtDesc(Pageable pageable);
}
