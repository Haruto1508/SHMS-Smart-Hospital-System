package com.shms.cms.domain.exception;

import com.shms.common.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum CmsErrorCode implements ErrorCode {
    NOT_FOUND("CMS_NOT_FOUND", "cms.error.not_found", HttpStatus.NOT_FOUND),
    DUPLICATE_SLUG("CMS_DUPLICATE_SLUG", "cms.error.duplicate_slug", HttpStatus.CONFLICT),
    ALREADY_PUBLISHED("CMS_ALREADY_PUBLISHED", "cms.error.already_published", HttpStatus.CONFLICT);

    private final String code;
    private final String messageKey;
    private final HttpStatus httpStatus;
}
