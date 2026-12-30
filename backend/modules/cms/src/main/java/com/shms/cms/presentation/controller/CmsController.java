package com.shms.cms.presentation.controller;

import com.shms.cms.application.usecase.CreateCmsContentUseCase;
import com.shms.cms.application.usecase.GetContentBySlugUseCase;
import com.shms.cms.application.usecase.ListPublishedContentsUseCase;
import com.shms.cms.application.usecase.PublishCmsContentUseCase;
import com.shms.cms.domain.model.CmsContent;
import com.shms.cms.infrastructure.persistence.CmsContentRepository;
import com.shms.common.i18n.MessageResolver;
import com.shms.common.response.ApiResponse;
import com.shms.common.response.PageResponse;
import com.shms.common.util.PaginationUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * REST controller for public CMS content queries and admin publishing commands.
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class CmsController {

    private final CreateCmsContentUseCase createUseCase;
    private final PublishCmsContentUseCase publishUseCase;
    private final ListPublishedContentsUseCase listPublishedUseCase;
    private final GetContentBySlugUseCase getBySlugUseCase;
    private final CmsContentRepository contentRepository;
    private final MessageResolver messageResolver;

    @GetMapping("/cms/contents")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PageResponse<CmsContent>>> listAllForAdmin(Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(HttpStatus.OK.value(),
                messageResolver.resolve("cms.content.list"),
                PaginationUtils.fromPage(contentRepository.findAll(pageable), c -> c)));
    }

    @GetMapping("/public/cms/contents")
    public ResponseEntity<ApiResponse<PageResponse<CmsContent>>> listPublished(Pageable pageable) {
        PageResponse<CmsContent> data = listPublishedUseCase.execute(pageable);
        return ResponseEntity.ok(ApiResponse.ok(HttpStatus.OK.value(), messageResolver.resolve("cms.content.list"), data));
    }

    @GetMapping("/public/cms/contents/{slug}")
    public ResponseEntity<ApiResponse<CmsContent>> getBySlug(@PathVariable String slug) {
        CmsContent data = getBySlugUseCase.execute(slug);
        return ResponseEntity.ok(ApiResponse.ok(HttpStatus.OK.value(), messageResolver.resolve("cms.content.found"), data));
    }

    @PostMapping("/cms/contents")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<CmsContent>> create(
            @RequestParam String contentType,
            @RequestParam String slug,
            @RequestParam String title,
            @RequestParam String body) {
        CmsContent data = createUseCase.execute(contentType, slug, title, body);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(HttpStatus.CREATED.value(), messageResolver.resolve("cms.content.created"), data));
    }

    @PostMapping("/cms/contents/{id}/publish")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<CmsContent>> publish(@PathVariable UUID id) {
        CmsContent data = publishUseCase.execute(id);
        return ResponseEntity.ok(ApiResponse.ok(HttpStatus.OK.value(), messageResolver.resolve("cms.content.published"), data));
    }
}
