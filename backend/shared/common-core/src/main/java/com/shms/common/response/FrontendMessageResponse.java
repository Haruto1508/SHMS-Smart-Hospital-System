package com.shms.common.response;

import com.shms.common.i18n.MessageResolver;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

/**
 * Helper component that resolves localized frontend notification messages from
 * {@code ResponseMessageCode} keys and builds standardized {@link ApiResponse} envelopes.
 */
@Component
@RequiredArgsConstructor
public class FrontendMessageResponse {

    private final MessageResolver messageResolver;

    /**
     * Builds an HTTP 200 OK response using a localized message key.
     */
    public <T> ResponseEntity<ApiResponse<T>> ok(String messageCode, T data, Object... args) {
        return build(HttpStatus.OK, messageCode, data, args);
    }

    /**
     * Builds an HTTP 201 Created response using a localized message key.
     */
    public <T> ResponseEntity<ApiResponse<T>> created(String messageCode, T data, Object... args) {
        return build(HttpStatus.CREATED, messageCode, data, args);
    }

    /**
     * Builds a standardized response for any HTTP status using a localized message key.
     */
    public <T> ResponseEntity<ApiResponse<T>> build(HttpStatus status, String messageCode, T data, Object... args) {
        String message = messageResolver.resolve(messageCode, args);
        return ResponseEntity.status(status)
                .body(ApiResponse.ok(status.value(), messageCode, message, data));
    }
}
