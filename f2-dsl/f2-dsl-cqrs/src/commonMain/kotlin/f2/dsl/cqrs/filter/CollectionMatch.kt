package f2.dsl.cqrs.filter

data class CollectionMatch<T>(
    val values: Collection<T>,
    override val isNegative: Boolean = false
): Match<T> {
    override fun <R> map(transform: (value: T) -> R): Match<R> = CollectionMatch(
        values = values.map(transform),
        isNegative = isNegative
    )

    override fun not() = copy(isNegative = !isNegative)
}
