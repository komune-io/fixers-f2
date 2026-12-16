package f2.spring.observability.opentelemetry

/**
 * Properties for OpenTelemetry metrics specific to F2.
 */
data class F2OpenTelemetryMetricsProperties(
    /**
     * Explicit metrics endpoint for OpenTelemetry.
     * When set, overrides the derived endpoint from the base endpoint.
     */
    val endpoint: String? = null
)
