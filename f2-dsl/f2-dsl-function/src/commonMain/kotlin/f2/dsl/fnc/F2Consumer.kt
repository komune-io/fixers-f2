package f2.dsl.fnc

import kotlinx.coroutines.flow.Flow

/**
 * Type alias for a suspend function that consumes a Flow of type T.
 */
@Deprecated("No longer a supertype of F2Consumer, which is now a plain fun interface: use F2Consumer.")
typealias F2LambdaConsumer<T> = suspend (Flow<T>) -> Unit

/**
 * Fun interface representing a consumer of a Flow of type T.
 */
fun interface F2Consumer<T> {
    /**
     * Invokes the consumer with the given Flow of type T.
     *
     * @param msg The Flow of type T to be consumed.
     */
    suspend operator fun invoke(msg: Flow<T>)
}
