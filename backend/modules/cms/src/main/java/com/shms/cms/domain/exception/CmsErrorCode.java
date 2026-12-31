package com.shms.cms.domain.exception;

import com.shms.common.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

/**
 * Domain exception error codes for the cms module mapped to {@link CmsErrorMessageCode} keys.
 */
@Getter
@RequiredArgsConstructor
public enum CmsErrorCode implements ErrorCode {

    NOT_FOUND("CMS_NOT_FOUND", CmsErrorMessageCode.NOT_FOUND, HttpStatus.NOT_FOUND),
    DUPLICATE_SLUG("CMS_DUPLICATE_SLUG", CmsErrorMessageCode.DUPLICATE_SLUG, HttpStatus.CONFLICT),
    ALREADY_PUBLISHED("CMS_ALREADY_PUBLISHED", CmsErrorMessageCode.ALREADY_PUBLISHED, HttpStatus.CONFLICT);

    private final String code;
    private final String messageKey;
    private final HttpStatus httpStatus;
}