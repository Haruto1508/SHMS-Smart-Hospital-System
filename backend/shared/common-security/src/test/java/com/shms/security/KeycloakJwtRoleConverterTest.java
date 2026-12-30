package com.shms.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KeycloakJwtRoleConverterTest {

    private final KeycloakJwtRoleConverter converter = new KeycloakJwtRoleConverter();

    @Test
    void convert_shouldMapRealmRolesToSpringAuthorities() {
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "none")
                .claim("sub", "user-123")
                .claim("realm_access", Map.of("roles", List.of("DOCTOR", "DIAGNOSTIC_REVIEWER")))
                .build();

        Collection<GrantedAuthority> authorities = converter.convert(jwt);
        assertEquals(2, authorities.size());
        assertTrue(authorities.stream().anyMatch(a -> a.getAuthority().equals("ROLE_DOCTOR")));
        assertTrue(authorities.stream().anyMatch(a -> a.getAuthority().equals("ROLE_DIAGNOSTIC_REVIEWER")));
    }

    @Test
    void convert_shouldReturnEmptyWhenRealmAccessMissing() {
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "none")
                .claim("sub", "user-123")
                .build();

        assertTrue(converter.convert(jwt).isEmpty());
    }
}
