package f2.spring.observability.opentelemetry

/**
 * Properties for OpenTelemetry traces specific to F2.
 */
data class F2OpenTelemetryTracesProperties(
    /**
     * Explicit traces endpoint for OpenTelemetry.
     * When set, overrides the derived endpoint from the base endpoint.
     */
    val endpoint: String? = null
)
