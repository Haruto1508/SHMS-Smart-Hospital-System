package com.shms.common.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Standard API response envelope returned by all SHMS REST endpoints.
 *
 * @param <T> payload type
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

    /** HTTP status code representing the outcome of the request. */
    private int status;

    /** Stable message/error code allowing the frontend to identify or localize the outcome. */
    private String code;

    /** Localized message resolved from a message key. */
    private String message;

    /** Optional response payload. */
    private T data;

    /** UTC timestamp when the response was created. */
    private Instant timestamp;

    /**
     * Builds a successful response containing data without an explicit message code.
     */
    public static <T> ApiResponse<T> ok(int status, String message, T data) {
        return ok(status, null, message, data);
    }

    /**
     * Builds a successful response containing a message code and data payload.
     */
    public static <T> ApiResponse<T> ok(int status, String code, String message, T data) {
        return ApiResponse.<T>builder()
                .status(status)
                .code(code)
                .message(message)
                .data(data)
                .timestamp(Instant.now())
                .build();
    }

    /**
     * Builds an error response without an explicit error code.
     */
    public static <T> ApiResponse<T> error(int status, String message) {
        return error(status, null, message);
    }

    /**
     * Builds an error response containing a stable machine error code and localized message.
     */
    public static <T> ApiResponse<T> error(int status, String code, String message) {
        return ApiResponse.<T>builder()
                .status(status)
                .code(code)
                .message(message)
                .timestamp(Instant.now())
                .build();
    }
}
