package f2.dsl.cqrs.filter

data class ExactMatch<T>(
    val value: T,
    override val isNegative: Boolean = false
): Match<T> {
    override fun <R> map(transform: (value: T) -> R): Match<R> = ExactMatch(
        value = transform(value),
        isNegative = isNegative
    )

    override fun not() = copy(isNegative = !isNegative)
}
