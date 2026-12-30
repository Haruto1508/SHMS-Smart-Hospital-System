package com.shms.security;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Shared stateless OAuth2 JWT resource server auto-configuration for all SHMS servlet microservices.
 * Eliminates duplicating identical {@code SecurityConfig} classes across services while keeping
 * per-service JWT verification and {@code @PreAuthorize} method security enabled.
 */
@AutoConfiguration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@EnableMethodSecurity
@EnableConfigurationProperties(ShmsSecurityProperties.class)
public class ShmsSecurityAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(SecurityFilterChain.class)
    public SecurityFilterChain shmsSecurityFilterChain(HttpSecurity http,
                                                       ShmsSecurityProperties properties) throws Exception {
        String[] publicGets = properties.getPublicGetPaths().toArray(String[]::new);

        return http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> {
                    auth.requestMatchers("/actuator/health/**", "/actuator/info").permitAll();
                    if (publicGets.length > 0) {
                        auth.requestMatchers(HttpMethod.GET, publicGets).permitAll();
                    }
                    auth.anyRequest().authenticated();
                })
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())))
                .build();
    }

    @Bean
    @ConditionalOnMissingBean(JwtDecoder.class)
    public JwtDecoder shmsMultiIssuerJwtDecoder(ShmsSecurityProperties properties) {
        if (properties.getIssuerUris() != null && !properties.getIssuerUris().isEmpty()) {
            return new MultiIssuerJwtDecoder(properties.getIssuerUris());
        }
        return new MultiIssuerJwtDecoder(java.util.List.of(
                "http://localhost:8180/realms/shms",
                "http://localhost:8180/realms/shms-staff"));
    }

    private JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(new KeycloakJwtRoleConverter());
        return converter;
    }
}
