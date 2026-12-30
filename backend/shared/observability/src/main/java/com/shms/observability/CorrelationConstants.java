package com.shms.observability;

/**
 * Shared HTTP header and MDC keys for distributed request correlation.
 */
public final class CorrelationConstants {

    private CorrelationConstants() {
        // Constants holder
    }

    public static final String HEADER_CORRELATION_ID = "X-Correlation-Id";
    public static final String HEADER_IDEMPOTENCY_KEY = "Idempotency-Key";
    public static final String MDC_CORRELATION_ID = "correlationId";
}
