package com.shms.gateway.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.time.Duration;

/**
 * Verifies against the matching Keycloak realm's UserInfo endpoint ({@code shms} or {@code shms-staff})
 * that the server-held access token still belongs to an active user session.
 */
@Component
public class KeycloakSessionVerifier {

    private final WebClient webClient;
    private final String patientUserInfoUri;
    private final String staffUserInfoUri;

    public KeycloakSessionVerifier(
            @Value("${spring.security.oauth2.client.provider.keycloak.issuer-uri:http://localhost:8180/realms/shms}")
            String patientIssuerUri,
            @Value("${shms.bff.staff-issuer-uri:http://localhost:8180/realms/shms-staff}")
            String staffIssuerUri) {
        this.webClient = WebClient.builder().build();
        this.patientUserInfoUri = patientIssuerUri.replaceAll("/+$", "") + "/protocol/openid-connect/userinfo";
        this.staffUserInfoUri = staffIssuerUri.replaceAll("/+$", "") + "/protocol/openid-connect/userinfo";
    }

    /**
     * Checks session liveness against the UserInfo endpoint of the realm that issued the token.
     */
    public Mono<Boolean> isSessionActive(String accessToken, String registrationId) {
        if (accessToken == null || accessToken.isBlank()) {
            return Mono.just(false);
        }
        String uri = "keycloak-staff".equals(registrationId) ? staffUserInfoUri : patientUserInfoUri;
        return webClient.get()
                .uri(uri)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                .retrieve()
                .toBodilessEntity()
                .timeout(Duration.ofSeconds(3))
                .map(resp -> resp.getStatusCode().is2xxSuccessful())
                .onErrorResume(WebClientResponseException.Unauthorized.class, ex -> Mono.just(false))
                .onErrorResume(WebClientResponseException.Forbidden.class, ex -> Mono.just(false))
                .onErrorReturn(false);
    }
}
