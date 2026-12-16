package f2.spring.observability.opentelemetry

/**
 * Properties for OpenTelemetry logs specific to F2.
 */
data class F2OpenTelemetryLogsProperties(
    /**
     * Explicit logs endpoint for OpenTelemetry.
     * When set, overrides the derived endpoint from the base endpoint.
     */
    val endpoint: String? = null
)
