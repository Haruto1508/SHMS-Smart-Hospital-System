package com.shms.gateway.config;

import com.nimbusds.jwt.JWTParser;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoders;
import reactor.core.publisher.Mono;

import java.text.ParseException;
import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Reactive {@link ReactiveJwtDecoder} validating tokens from either the patient realm ({@code shms})
 * or the hospital staff realm ({@code shms-staff}) lazily.
 */
public class MultiIssuerReactiveJwtDecoder implements ReactiveJwtDecoder {

    private final Set<String> allowedIssuers;
    private final Map<String, ReactiveJwtDecoder> cache = new ConcurrentHashMap<>();

    public MultiIssuerReactiveJwtDecoder(Collection<String> allowedIssuers) {
        this.allowedIssuers = allowedIssuers.stream()
                .map(s -> s.replaceAll("/+$", ""))
                .collect(Collectors.toUnmodifiableSet());
    }

    @Override
    public Mono<Jwt> decode(String token) {
        String issuer = extractIssuer(token);
        if (issuer == null || !allowedIssuers.contains(issuer)) {
            return Mono.error(new BadJwtException("Untrusted JWT issuer: " + issuer));
        }
        ReactiveJwtDecoder decoder = cache.computeIfAbsent(issuer, ReactiveJwtDecoders::fromIssuerLocation);
        return decoder.decode(token);
    }

    private String extractIssuer(String token) {
        try {
            String iss = JWTParser.parse(token).getJWTClaimsSet().getIssuer();
            return iss == null ? null : iss.replaceAll("/+$", "");
        } catch (ParseException ex) {
            return null;
        }
    }
}
