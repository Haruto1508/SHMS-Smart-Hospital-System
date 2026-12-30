package com.shms.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Collections;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Helper utilities for inspecting the authenticated Keycloak principal inside business use cases.
 */
public final class SecurityContextUtils {

    private SecurityContextUtils() {
        // Utility class
    }

    /**
     * Returns the current Keycloak user subject ({@code sub}) if authenticated with a JWT.
     */
    public static Optional<String> getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof Jwt jwt) {
            return Optional.ofNullable(jwt.getSubject());
        }
        return Optional.empty();
    }

    /**
     * Returns the current role names stripped of the {@code ROLE_} prefix.
     */
    public static Set<String> getCurrentRoles() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) {
            return Collections.emptySet();
        }
        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .map(a -> a.startsWith("ROLE_") ? a.substring(5) : a)
                .collect(Collectors.toUnmodifiableSet());
    }

    /**
     * Checks whether the current authenticated principal holds the specified role.
     */
    public static boolean hasRole(String role) {
        return getCurrentRoles().contains(role);
    }
}
