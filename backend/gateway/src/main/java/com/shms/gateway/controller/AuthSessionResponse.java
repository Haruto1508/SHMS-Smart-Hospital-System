package com.shms.gateway.controller;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.List;

/**
 * Sanitized BFF session payload returned to browser portals.
 * Intentionally never exposes raw access or refresh tokens.
 */
@Getter
@Builder
public class AuthSessionResponse {

    private int status;
    private String message;
    private SessionData data;
    private Instant timestamp;

    @Getter
    @Builder
    public static class SessionData {
        private boolean authenticated;
        private String userId;
        private String username;
        private String email;
        private List<String> roles;
    }
}
