package f2.dsl.cqrs.filter

data class ComparableMatch<T>(
    val value: T,
    val condition: ComparableMatchCondition,
    override val isNegative: Boolean = false
): Match<T> {
    override fun <R> map(transform: (value: T) -> R): Match<R> = ComparableMatch(
        value = transform(value),
        condition = condition,
        isNegative = isNegative
    )

    override fun not(): Match<T> = copy(isNegative = !isNegative)
}
