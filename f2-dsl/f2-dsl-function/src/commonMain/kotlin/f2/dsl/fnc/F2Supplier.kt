package f2.dsl.fnc

import kotlinx.coroutines.flow.Flow

/**
 * Type alias for a suspend function that supplies a Flow of type R.
 */
@Deprecated(
    "No longer a supertype of F2Supplier, now a plain fun interface: declare an F2Supplier, " +
        "and wrap an existing lambda as F2Supplier { lambda() }.",
)
typealias F2LambdaSupplier<R> = suspend () -> Flow<R>

/**
 * Fun interface representing a supplier of a Flow of type R.
 */
fun interface F2Supplier<R> {
    /**
     * Invokes the supplier to get a Flow of type R.
     *
     * @return The Flow of type R.
     */
    // The F2 wire shape: suspend to open the call (an HTTP request, a bean lookup), then a Flow of its results.
    @Suppress("SuspendFunWithFlowReturnType")
    suspend operator fun invoke(): Flow<R>
}
