package com.shms.security;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * Externalized security configuration allowing individual microservices to declare
 * public read-only GET endpoints and trusted multi-realm Keycloak issuers
 * without duplicating {@code SecurityFilterChain} code.
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "shms.security")
public class ShmsSecurityProperties {

    /** Unauthenticated GET ant-path patterns specific to a microservice. */
    private List<String> publicGetPaths = new ArrayList<>();

    /**
     * Optional list of trusted OIDC issuer URIs (e.g., patient realm and staff realm).
     * When non-empty, enables multi-issuer JWT verification across all configured realms.
     */
    private List<String> issuerUris = new ArrayList<>();
}
