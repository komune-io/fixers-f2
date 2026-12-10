package f2.dsl.fnc

import kotlinx.coroutines.flow.Flow

/**
 * Type alias for a suspend function that transforms a Flow of type T to a Flow of type R.
 */
typealias F2LambdaFunction<T, R> = suspend (Flow<T>) -> Flow<R>

/**
 * Fun interface representing a function that transforms a Flow of type T to a Flow of type R.
 */
// IMPLEMENTING_SUSPEND_FUNCTION_INTERFACE is suppressed here and on F2Supplier, F2SupplierSingle and
// F2Consumer for one reason. The suspend function-type supertype is load-bearing on the JVM: Spring Cloud
// Function registers F2 beans as Kotlin Function1/Function2 lambdas. Kotlin/JS only fails when an instance
// is upcast to the function type and invoked as a plain value: on JS, call invoke() and do not upcast.
@Suppress("IMPLEMENTING_SUSPEND_FUNCTION_INTERFACE")
fun interface F2Function<in T, out R> : F2LambdaFunction<T, R> {
    /**
     * Invokes the function with the given Flow of type T and returns a Flow of type R.
     *
     * @param msgs The Flow of type T to be transformed.
     * @return The transformed Flow of type R.
     */
    // The F2 wire shape: suspend to open the call (an HTTP request, a bean lookup), then a Flow of its results.
    @Suppress("SuspendFunWithFlowReturnType")
    override suspend operator fun invoke(msgs: Flow<T>): Flow<R>
}
