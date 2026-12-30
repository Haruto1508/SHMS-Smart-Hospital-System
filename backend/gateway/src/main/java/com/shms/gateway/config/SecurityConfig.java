package com.shms.gateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.client.oidc.web.server.logout.OidcClientInitiatedServerLogoutSuccessHandler;
import org.springframework.security.oauth2.client.registration.ReactiveClientRegistrationRepository;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.authentication.ServerAuthenticationSuccessHandler;
import org.springframework.security.web.server.authentication.logout.ServerLogoutSuccessHandler;
import org.springframework.security.web.server.util.matcher.ServerWebExchangeMatchers;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsConfigurationSource;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

import java.net.URI;
import java.util.Arrays;
import java.util.List;

/**
 * Dual-realm reactive BFF security configuration separating Patient login ({@code shms})
 * from Hospital Staff &amp; Admin login ({@code shms-staff}).
 */
@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Value("${shms.cors.allowed-origins:http://localhost:5173,http://localhost:5174,http://localhost:5175,http://localhost:5176}")
    private String allowedOrigins;

    @Value("${shms.bff.post-login-redirect:http://localhost:5173/}")
    private String patientPostLoginRedirect;

    @Value("${shms.bff.staff-post-login-redirect:http://localhost:5174/}")
    private String staffPostLoginRedirect;

    @Value("${shms.bff.post-logout-redirect:http://localhost:5173/}")
    private String postLogoutRedirect;

    @Value("${spring.security.oauth2.client.provider.keycloak.issuer-uri:http://localhost:8180/realms/shms}")
    private String patientIssuerUri;

    @Value("${shms.bff.staff-issuer-uri:http://localhost:8180/realms/shms-staff}")
    private String staffIssuerUri;

    @Bean
    public ReactiveJwtDecoder reactiveJwtDecoder() {
        return new MultiIssuerReactiveJwtDecoder(List.of(patientIssuerUri, staffIssuerUri));
    }

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(
            ServerHttpSecurity http,
            ReactiveClientRegistrationRepository clientRegistrationRepository) {
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .authorizeExchange(exchange -> exchange
                        .pathMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .pathMatchers("/actuator/health/**", "/actuator/info").permitAll()
                        .pathMatchers("/api/v1/auth/me", "/oauth2/**", "/login/**", "/logout").permitAll()
                        .pathMatchers("/api/v1/public/**", "/api/v1/queues/public-display/**").permitAll()
                        .anyExchange().authenticated()
                )
                .oauth2Login(login -> login
                        .authenticationSuccessHandler(realmAwareSuccessHandler()))
                .logout(logout -> logout
                        .requiresLogout(ServerWebExchangeMatchers.pathMatchers("/logout"))
                        .logoutSuccessHandler(oidcLogoutSuccessHandler(clientRegistrationRepository)))
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> jwt.jwtDecoder(reactiveJwtDecoder())))
                .build();
    }

    private ServerAuthenticationSuccessHandler realmAwareSuccessHandler() {
        return (webFilterExchange, authentication) -> {
            String target = patientPostLoginRedirect;
            if (authentication instanceof OAuth2AuthenticationToken oauth
                    && "keycloak-staff".equals(oauth.getAuthorizedClientRegistrationId())) {
                target = staffPostLoginRedirect;
            }
            var response = webFilterExchange.getExchange().getResponse();
            response.setStatusCode(HttpStatus.FOUND);
            response.getHeaders().setLocation(URI.create(target));
            return response.setComplete();
        };
    }

    private ServerLogoutSuccessHandler oidcLogoutSuccessHandler(
            ReactiveClientRegistrationRepository clientRegistrationRepository) {
        OidcClientInitiatedServerLogoutSuccessHandler handler =
                new OidcClientInitiatedServerLogoutSuccessHandler(clientRegistrationRepository);
        handler.setPostLogoutRedirectUri(postLogoutRedirect);
        return handler;
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(Arrays.stream(allowedOrigins.split(",")).map(String::trim).toList());
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type", "Idempotency-Key", "X-Correlation-Id", "Accept-Language"));
        config.setExposedHeaders(List.of("X-Correlation-Id"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
