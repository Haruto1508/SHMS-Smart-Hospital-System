package com.shms.common.exception;

import com.shms.common.i18n.MessageResolver;
import com.shms.common.response.ApiResponse;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.stream.Collectors;

/**
 * Global exception handler translating business, validation, HTTP, and unexpected exceptions
 * into {@link ApiResponse}. Resolves all messages from {@link ErrorMessageCode} and never leaks
 * stack traces to the frontend.
 */
@Slf4j
@Order(Ordered.LOWEST_PRECEDENCE)
@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    private final MessageResolver messageResolver;

    /**
     * Handles domain-specific business exceptions carrying an {@link ErrorCode}.
     */
    @ExceptionHandler(BaseBusinessException.class)
    public ResponseEntity<ApiResponse<Void>> handleBusinessException(BaseBusinessException ex) {
        ErrorCode errorCode = ex.getErrorCode();
        String message = messageResolver.resolve(errorCode.getMessageKey(), ex.getMessageArgs());
        log.warn("Business exception [{}]: {}", errorCode.getCode(), errorCode.getMessageKey());
        return ResponseEntity
                .status(errorCode.getHttpStatus())
                .body(ApiResponse.error(errorCode.getHttpStatus().value(), errorCode.getCode(), message));
    }

    /**
     * Handles bean validation errors raised by {@code @Valid} request DTOs.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidationException(MethodArgumentNotValidException ex) {
        String fields = ex.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getField)
                .distinct()
                .collect(Collectors.joining(", "));
        CommonErrorCode errorCode = CommonErrorCode.VALIDATION_FAILED;
        String message = messageResolver.resolve(errorCode.getMessageKey(), fields);
        return ResponseEntity
                .status(errorCode.getHttpStatus())
                .body(ApiResponse.error(errorCode.getHttpStatus().value(), errorCode.getCode(), message));
    }

    /**
     * Handles parameter-level validation errors raised by {@code @Validated}.
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponse<Void>> handleConstraintViolation(ConstraintViolationException ex) {
        String fields = ex.getConstraintViolations().stream()
                .map(ConstraintViolation::getPropertyPath)
                .map(Object::toString)
                .distinct()
                .collect(Collectors.joining(", "));
        CommonErrorCode errorCode = CommonErrorCode.VALIDATION_FAILED;
        String message = messageResolver.resolve(errorCode.getMessageKey(), fields);
        return ResponseEntity
                .status(errorCode.getHttpStatus())
                .body(ApiResponse.error(errorCode.getHttpStatus().value(), errorCode.getCode(), message));
    }

    /**
     * Handles malformed JSON payloads, invalid parameter types, or missing required query params.
     */
    @ExceptionHandler({
            HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class,
            HttpRequestMethodNotSupportedException.class
    })
    public ResponseEntity<ApiResponse<Void>> handleBadRequestExceptions(Exception ex) {
        log.warn("Bad request exception: {}", ex.getMessage());
        CommonErrorCode errorCode = CommonErrorCode.BAD_REQUEST;
        String message = messageResolver.resolve(errorCode.getMessageKey());
        return ResponseEntity
                .status(errorCode.getHttpStatus())
                .body(ApiResponse.error(errorCode.getHttpStatus().value(), errorCode.getCode(), message));
    }

    /**
     * Handles requests to unknown API routes so they return 404 instead of 500.
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleNoResourceFound(NoResourceFoundException ex) {
        log.warn("Resource not found: {}", ex.getResourcePath());
        CommonErrorCode errorCode = CommonErrorCode.RESOURCE_NOT_FOUND;
        String message = messageResolver.resolve(errorCode.getMessageKey());
        return ResponseEntity
                .status(errorCode.getHttpStatus())
                .body(ApiResponse.error(errorCode.getHttpStatus().value(), errorCode.getCode(), message));
    }

    /**
     * Fallback handler for unexpected technical exceptions.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleUnexpectedException(Exception ex) {
        log.error("Unhandled exception occurred", ex);
        CommonErrorCode errorCode = CommonErrorCode.INTERNAL_ERROR;
        String message = messageResolver.resolve(errorCode.getMessageKey());
        return ResponseEntity
                .status(errorCode.getHttpStatus())
                .body(ApiResponse.error(errorCode.getHttpStatus().value(), errorCode.getCode(), message));
    }
}
