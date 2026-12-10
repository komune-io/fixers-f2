package f2.dsl.fnc

import kotlinx.coroutines.flow.Flow

/**
 * Type alias for a suspend function that consumes a Flow of type T.
 */
typealias F2LambdaConsumer<T> = suspend (Flow<T>) -> Unit

/**
 * Fun interface representing a consumer of a Flow of type T.
 */
// The suspend function-type supertype is load-bearing on the JVM: Spring Cloud Function registers F2 beans
// as Kotlin Function1/Function2 lambdas. Kotlin/JS only fails when an instance is upcast to the function type
// and invoked as a plain value: on JS, call invoke() and do not upcast.
@Suppress("IMPLEMENTING_SUSPEND_FUNCTION_INTERFACE")
fun interface F2Consumer<T> : F2LambdaConsumer<T> {
    /**
     * Invokes the consumer with the given Flow of type T.
     *
     * @param msg The Flow of type T to be consumed.
     */
    override suspend operator fun invoke(msg: Flow<T>)
}
