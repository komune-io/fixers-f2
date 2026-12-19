package f2.dsl.fnc

import kotlinx.coroutines.flow.Flow

/**
 * Type alias for a suspend function that transforms a Flow of type T to a Flow of type R.
 */
@Deprecated(
    "No longer a supertype of F2Function, now a plain fun interface: declare an F2Function, " +
        "and wrap an existing lambda as F2Function { msgs -> lambda(msgs) }.",
)
typealias F2LambdaFunction<T, R> = suspend (Flow<T>) -> Flow<R>

/**
 * Fun interface representing a function that transforms a Flow of type T to a Flow of type R.
 */
fun interface F2Function<in T, out R> {
    /**
     * Invokes the function with the given Flow of type T and returns a Flow of type R.
     *
     * @param msgs The Flow of type T to be transformed.
     * @return The transformed Flow of type R.
     */
    // The F2 wire shape: suspend to open the call (an HTTP request, a bean lookup), then a Flow of its results.
    @Suppress("SuspendFunWithFlowReturnType")
    suspend operator fun invoke(msgs: Flow<T>): Flow<R>
}
