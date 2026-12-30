package com.shms.cms.application.usecase;

import com.shms.cms.domain.model.CmsContent;
import com.shms.cms.infrastructure.persistence.CmsContentRepository;
import com.shms.common.response.PageResponse;
import com.shms.common.util.PaginationUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ListPublishedContentsUseCase {

    private final CmsContentRepository contentRepository;

    @Transactional(readOnly = true)
    public PageResponse<CmsContent> execute(Pageable pageable) {
        return PaginationUtils.fromPage(
                contentRepository.findByPublishedTrueOrderByPublishedAtDesc(pageable), c -> c);
    }
}
