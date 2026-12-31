package com.shms.common.exception;

import com.shms.common.i18n.MessageResolver;
import com.shms.common.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Translates persistence concurrency and constraint violations into HTTP 409 responses
 * when Spring DAO exceptions are present on the classpath.
 */
@Slf4j
@Order(Ordered.HIGHEST_PRECEDENCE)
@ConditionalOnClass(DataIntegrityViolationException.class)
@RestControllerAdvice
@RequiredArgsConstructor
public class PersistenceExceptionHandler {

    private final MessageResolver messageResolver;

    /**
     * Handles unique constraint and foreign key violations without leaking SQL details.
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse<Void>> handleDataIntegrity(DataIntegrityViolationException ex) {
        log.warn("Data integrity violation: {}", ex.getMostSpecificCause().getMessage());
        CommonErrorCode errorCode = CommonErrorCode.CONFLICT;
        String message = messageResolver.resolve(errorCode.getMessageKey());
        return ResponseEntity
                .status(errorCode.getHttpStatus())
                .body(ApiResponse.error(errorCode.getHttpStatus().value(), errorCode.getCode(), message));
    }

    /**
     * Handles concurrent update conflicts raised by {@code @Version} optimistic locking.
     */
    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<ApiResponse<Void>> handleOptimisticLock(OptimisticLockingFailureException ex) {
        log.warn("Optimistic locking conflict: {}", ex.getMessage());
        CommonErrorCode errorCode = CommonErrorCode.CONFLICT;
        String message = messageResolver.resolve(errorCode.getMessageKey());
        return ResponseEntity
                .status(errorCode.getHttpStatus())
                .body(ApiResponse.error(errorCode.getHttpStatus().value(), errorCode.getCode(), message));
    }
}
