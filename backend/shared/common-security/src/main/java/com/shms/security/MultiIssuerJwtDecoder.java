package com.shms.security;

import com.nimbusds.jwt.JWTParser;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.JwtDecoders;

import java.text.ParseException;
import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Servlet {@link JwtDecoder} supporting multiple trusted Keycloak realms
 * (e.g., {@code shms} for patients and {@code shms-staff} for hospital staff).
 * Resolves each realm's decoder lazily so services can start even if a realm is not yet imported.
 */
public class MultiIssuerJwtDecoder implements JwtDecoder {

    private final Set<String> allowedIssuers;
    private final Map<String, JwtDecoder> delegateCache = new ConcurrentHashMap<>();

    public MultiIssuerJwtDecoder(Collection<String> allowedIssuers) {
        this.allowedIssuers = allowedIssuers.stream()
                .map(s -> s.replaceAll("/+$", ""))
                .collect(Collectors.toUnmodifiableSet());
    }

    @Override
    public Jwt decode(String token) throws JwtException {
        String issuer = extractIssuer(token);
        if (issuer == null || !allowedIssuers.contains(issuer)) {
            throw new BadJwtException("Untrusted JWT issuer: " + issuer);
        }
        JwtDecoder delegate = delegateCache.computeIfAbsent(issuer, JwtDecoders::fromIssuerLocation);
        return delegate.decode(token);
    }

    private String extractIssuer(String token) {
        try {
            String iss = JWTParser.parse(token).getJWTClaimsSet().getIssuer();
            return iss == null ? null : iss.replaceAll("/+$", "");
        } catch (ParseException ex) {
            throw new BadJwtException("Malformed JWT", ex);
        }
    }
}
