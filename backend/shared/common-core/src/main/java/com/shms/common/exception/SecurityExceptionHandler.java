package com.shms.common.exception;

import com.shms.common.i18n.MessageResolver;
import com.shms.common.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Translates Spring Security exceptions into standardized {@link ApiResponse} payloads
 * when Spring Security is present on the classpath.
 */
@Slf4j
@Order(Ordered.HIGHEST_PRECEDENCE)
@ConditionalOnClass(AccessDeniedException.class)
@RestControllerAdvice
@RequiredArgsConstructor
public class SecurityExceptionHandler {

    private final MessageResolver messageResolver;

    /**
     * Handles role or permission denials ({@code @PreAuthorize} / authorization checks).
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Void>> handleAccessDenied(AccessDeniedException ex) {
        log.warn("Access denied: {}", ex.getMessage());
        CommonErrorCode errorCode = CommonErrorCode.FORBIDDEN;
        String message = messageResolver.resolve(errorCode.getMessageKey());
        return ResponseEntity
                .status(errorCode.getHttpStatus())
                .body(ApiResponse.error(errorCode.getHttpStatus().value(), errorCode.getCode(), message));
    }

    /**
     * Handles missing or invalid authentication credentials.
     */
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiResponse<Void>> handleAuthentication(AuthenticationException ex) {
        log.warn("Authentication failed: {}", ex.getMessage());
        CommonErrorCode errorCode = CommonErrorCode.UNAUTHORIZED;
        String message = messageResolver.resolve(errorCode.getMessageKey());
        return ResponseEntity
                .status(errorCode.getHttpStatus())
                .body(ApiResponse.error(errorCode.getHttpStatus().value(), errorCode.getCode(), message));
    }
}
