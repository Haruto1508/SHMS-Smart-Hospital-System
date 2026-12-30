package com.shms.gateway.filter;

import com.shms.observability.CorrelationConstants;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * Ensures every request flowing through the gateway carries an {@code X-Correlation-Id} header.
 */
@Component
public class CorrelationIdFilter implements GlobalFilter, Ordered {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String existingId = exchange.getRequest().getHeaders().getFirst(CorrelationConstants.HEADER_CORRELATION_ID);
        String correlationId = (existingId == null || existingId.isBlank())
                ? UUID.randomUUID().toString()
                : existingId;

        ServerHttpRequest mutatedRequest = exchange.getRequest().mutate()
                .header(CorrelationConstants.HEADER_CORRELATION_ID, correlationId)
                .build();

        exchange.getResponse().getHeaders().set(CorrelationConstants.HEADER_CORRELATION_ID, correlationId);
        return chain.filter(exchange.mutate().request(mutatedRequest).build());
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}
