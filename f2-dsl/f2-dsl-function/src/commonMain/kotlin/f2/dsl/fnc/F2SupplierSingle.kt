package f2.dsl.fnc

/**
 * Type alias for a suspend function that supplies a single value of type R.
 */
@Deprecated("No longer a supertype of F2SupplierSingle, which is now a plain fun interface: use F2SupplierSingle.")
typealias F2LambdaSupplierSingle<R> = suspend () -> R

/**
 * Fun interface representing a supplier of a single value of type R.
 */
fun interface F2SupplierSingle<R> {
    /**
     * Invokes the supplier to get a single value of type R.
     *
     * @return The single value of type R.
     */
    suspend operator fun invoke(): R
}
