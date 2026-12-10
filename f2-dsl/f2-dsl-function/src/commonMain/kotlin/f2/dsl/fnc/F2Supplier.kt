package f2.dsl.fnc

import kotlinx.coroutines.flow.Flow

/**
 * Type alias for a suspend function that supplies a Flow of type R.
 */
typealias F2LambdaSupplier<R> = suspend () -> Flow<R>

/**
 * Fun interface representing a supplier of a Flow of type R.
 */
// The suspend function-type supertype is load-bearing on the JVM: Spring Cloud Function registers F2 beans
// as Kotlin Function1/Function2 lambdas. Kotlin/JS only fails when an instance is upcast to the function type
// and invoked as a plain value: on JS, call invoke() and do not upcast.
@Suppress("IMPLEMENTING_SUSPEND_FUNCTION_INTERFACE")
fun interface F2Supplier<R> : F2LambdaSupplier<R> {
    /**
     * Invokes the supplier to get a Flow of type R.
     *
     * @return The Flow of type R.
     */
    // The F2 wire shape: suspend to open the call (an HTTP request, a bean lookup), then a Flow of its results.
    @Suppress("SuspendFunWithFlowReturnType")
    override suspend operator fun invoke(): Flow<R>
}

/**
 * Type alias for a suspend function that supplies a single value of type R.
 */
typealias F2LambdaSupplierSingle<R> = suspend () -> R

/**
 * Fun interface representing a supplier of a single value of type R.
 */
// The suspend function-type supertype is load-bearing on the JVM: Spring Cloud Function registers F2 beans
// as Kotlin Function1/Function2 lambdas. Kotlin/JS only fails when an instance is upcast to the function type
// and invoked as a plain value: on JS, call invoke() and do not upcast.
@Suppress("IMPLEMENTING_SUSPEND_FUNCTION_INTERFACE")
fun interface F2SupplierSingle<R> : F2LambdaSupplierSingle<R> {
    /**
     * Invokes the supplier to get a single value of type R.
     *
     * @return The single value of type R.
     */
    override suspend operator fun invoke(): R
}
