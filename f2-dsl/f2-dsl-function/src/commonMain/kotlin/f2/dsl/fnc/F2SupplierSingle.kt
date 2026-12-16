package f2.dsl.fnc

/**
 * Type alias for a suspend function that supplies a single value of type R.
 */
typealias F2LambdaSupplierSingle<R> = suspend () -> R

/**
 * Fun interface representing a supplier of a single value of type R.
 */
fun interface F2SupplierSingle<R> : F2LambdaSupplierSingle<R> {
    /**
     * Invokes the supplier to get a single value of type R.
     *
     * @return The single value of type R.
     */
    override suspend operator fun invoke(): R
}
