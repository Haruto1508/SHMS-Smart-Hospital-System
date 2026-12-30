package com.shms.gateway.controller;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.ReactiveOAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.web.server.WebSession;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthSessionControllerTest {

    private final ReactiveOAuth2AuthorizedClientService clientService =
            Mockito.mock(ReactiveOAuth2AuthorizedClientService.class);
    private final ReactiveJwtDecoder jwtDecoder = Mockito.mock(ReactiveJwtDecoder.class);
    private final KeycloakSessionVerifier sessionVerifier = Mockito.mock(KeycloakSessionVerifier.class);
    private final AuthSessionController controller =
            new AuthSessionController(clientService, jwtDecoder, sessionVerifier);

    @Test
    void currentSession_shouldReturnUnauthenticatedWhenNoUser() {
        var response = controller.currentSession(null, null, null).block();
        assert response != null && response.getBody() != null;
        assertFalse(response.getBody().getData().isAuthenticated());
        assertNull(response.getBody().getData().getUserId());
    }

    @Test
    void currentSession_shouldReadRealmRolesFromActiveAccessToken() {
        Instant now = Instant.now();
        OidcIdToken idToken = new OidcIdToken(
                "secret-id-token-value",
                now,
                now.plusSeconds(300),
                Map.of("sub", "kc-user-99", "preferred_username", "benhnhan1", "email", "benhnhan1@shms.local"));
        OidcUser user = new DefaultOidcUser(Collections.emptyList(), idToken);
        OAuth2AuthenticationToken authToken = new OAuth2AuthenticationToken(user, Collections.emptyList(), "keycloak");

        OAuth2AccessToken accessToken = new OAuth2AccessToken(
                OAuth2AccessToken.TokenType.BEARER, "raw-access-jwt", now, now.plusSeconds(300));
        OAuth2AuthorizedClient authorizedClient = Mockito.mock(OAuth2AuthorizedClient.class);
        when(authorizedClient.getAccessToken()).thenReturn(accessToken);
        when(clientService.loadAuthorizedClient("keycloak", authToken.getName()))
                .thenReturn(Mono.just(authorizedClient));
        when(sessionVerifier.isSessionActive("raw-access-jwt", "keycloak")).thenReturn(Mono.just(true));

        Jwt decodedAccess = Jwt.withTokenValue("raw-access-jwt")
                .header("alg", "none")
                .claim("realm_access", Map.of("roles", List.of("PATIENT")))
                .build();
        when(jwtDecoder.decode(anyString())).thenReturn(Mono.just(decodedAccess));

        var response = controller.currentSession(user, authToken, Mockito.mock(WebSession.class)).block();
        assert response != null && response.getBody() != null;
        var data = response.getBody().getData();
        assertTrue(data.isAuthenticated());
        assertEquals("kc-user-99", data.getUserId());
        assertTrue(data.getRoles().contains("PATIENT"));
    }

    @Test
    void currentSession_shouldInvalidateSessionWhenKeycloakUserDeleted() {
        Instant now = Instant.now();
        OidcIdToken idToken = new OidcIdToken(
                "secret-id-token-value",
                now,
                now.plusSeconds(300),
                Map.of("sub", "deleted-user", "preferred_username", "deleted"));
        OidcUser user = new DefaultOidcUser(Collections.emptyList(), idToken);
        OAuth2AuthenticationToken authToken = new OAuth2AuthenticationToken(user, Collections.emptyList(), "keycloak");

        OAuth2AccessToken accessToken = new OAuth2AccessToken(
                OAuth2AccessToken.TokenType.BEARER, "revoked-jwt", now, now.plusSeconds(300));
        OAuth2AuthorizedClient authorizedClient = Mockito.mock(OAuth2AuthorizedClient.class);
        when(authorizedClient.getAccessToken()).thenReturn(accessToken);
        when(clientService.loadAuthorizedClient("keycloak", authToken.getName()))
                .thenReturn(Mono.just(authorizedClient));
        when(clientService.removeAuthorizedClient("keycloak", authToken.getName()))
                .thenReturn(Mono.empty());
        when(sessionVerifier.isSessionActive("revoked-jwt", "keycloak")).thenReturn(Mono.just(false));

        WebSession webSession = Mockito.mock(WebSession.class);
        when(webSession.invalidate()).thenReturn(Mono.empty());

        var response = controller.currentSession(user, authToken, webSession).block();
        assert response != null && response.getBody() != null;
        assertFalse(response.getBody().getData().isAuthenticated());
        verify(clientService).removeAuthorizedClient("keycloak", authToken.getName());
        verify(webSession).invalidate();
    }
}
