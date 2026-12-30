package com.shms.common.util;

import com.shms.common.response.PageResponse;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;

/**
 * Utility helpers for building standardized {@link PageResponse} payloads.
 */
public final class PaginationUtils {

    private PaginationUtils() {
        // Utility class
    }

    /**
     * Converts a Spring Data {@link Page} into a {@link PageResponse} using the provided mapper.
     */
    public static <S, T> PageResponse<T> fromPage(Page<S> page, Function<S, T> mapper) {
        List<T> items = page.getContent().stream()
                .map(mapper)
                .toList();

        return PageResponse.<T>builder()
                .items(items)
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .first(page.isFirst())
                .last(page.isLast())
                .build();
    }
}
