package com.shms.gateway.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.ReactiveOAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.WebSession;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Exposes safe current-session metadata for SPA portals using the BFF HttpOnly cookie.
 * Verifies the server-held access token against Keycloak UserInfo so deleted or disabled
 * users lose their session immediately instead of waiting for cookie/token expiration.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthSessionController {

    private final ReactiveOAuth2AuthorizedClientService authorizedClientService;
    private final ReactiveJwtDecoder jwtDecoder;
    private final KeycloakSessionVerifier sessionVerifier;

    @GetMapping("/me")
    public Mono<ResponseEntity<AuthSessionResponse>> currentSession(
            @AuthenticationPrincipal OidcUser oidcUser,
            Authentication authentication,
            WebSession webSession) {
        if (oidcUser == null || !(authentication instanceof OAuth2AuthenticationToken oauthToken)) {
            return Mono.just(unauthenticated());
        }

        return authorizedClientService
                .<OAuth2AuthorizedClient>loadAuthorizedClient(
                        oauthToken.getAuthorizedClientRegistrationId(),
                        oauthToken.getName())
                .flatMap(client -> {
                    String accessToken = client.getAccessToken().getTokenValue();
                    return sessionVerifier.isSessionActive(accessToken, oauthToken.getAuthorizedClientRegistrationId())
                            .flatMap(active -> {
                                if (!active) {
                                    log.info("Invalidating BFF session for inactive/deleted Keycloak user={}", oidcUser.getSubject());
                                    return invalidateSession(oauthToken, webSession).thenReturn(unauthenticated());
                                }
                                return buildAuthenticatedResponse(oidcUser, accessToken);
                            });
                })
                .switchIfEmpty(Mono.defer(() -> invalidateSession(oauthToken, webSession).thenReturn(unauthenticated())));
    }

    private Mono<ResponseEntity<AuthSessionResponse>> buildAuthenticatedResponse(OidcUser oidcUser, String accessToken) {
        Set<String> roles = new LinkedHashSet<>(extractRealmRoles(oidcUser.getClaims()));
        return jwtDecoder.decode(accessToken)
                .map(jwt -> extractRealmRoles(jwt.getClaims()))
                .onErrorReturn(Collections.emptyList())
                .map(accessRoles -> {
                    roles.addAll(accessRoles);
                    return ResponseEntity.ok(buildResponse(
                            AuthSessionResponse.SessionData.builder()
                                    .authenticated(true)
                                    .userId(oidcUser.getSubject())
                                    .username(oidcUser.getPreferredUsername())
                                    .email(oidcUser.getEmail())
                                    .roles(List.copyOf(roles))
                                    .build()));
                });
    }

    private Mono<Void> invalidateSession(OAuth2AuthenticationToken oauthToken, WebSession webSession) {
        Mono<Void> removeClient = authorizedClientService.removeAuthorizedClient(
                oauthToken.getAuthorizedClientRegistrationId(),
                oauthToken.getName());
        Mono<Void> invalidateWebSession = webSession != null ? webSession.invalidate() : Mono.empty();
        return removeClient.then(invalidateWebSession);
    }

    private ResponseEntity<AuthSessionResponse> unauthenticated() {
        return ResponseEntity.ok(buildResponse(
                AuthSessionResponse.SessionData.builder()
                        .authenticated(false)
                        .roles(Collections.emptyList())
                        .build()));
    }

    @SuppressWarnings("unchecked")
    private List<String> extractRealmRoles(Map<String, Object> claims) {
        Object claim = claims.get("realm_access");
        if (claim instanceof Map<?, ?> map && map.get("roles") instanceof Collection<?> roles) {
            return roles.stream().map(Object::toString).toList();
        }
        return Collections.emptyList();
    }

    private AuthSessionResponse buildResponse(AuthSessionResponse.SessionData data) {
        return AuthSessionResponse.builder()
                .status(HttpStatus.OK.value())
                .message("auth.session.retrieved")
                .data(data)
                .timestamp(Instant.now())
                .build();
    }
}
