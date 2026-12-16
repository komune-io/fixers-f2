package f2.dsl.cqrs.filter

data class OrMatch<T>(
    val matches: List<Match<T>>,
    override val isNegative: Boolean = false
): Match<T> {
    override fun <R> map(transform: (value: T) -> R) = OrMatch(
        matches = matches.map { it.map(transform) },
        isNegative = isNegative
    )

    override fun not(): Match<T> = copy(
        isNegative = !isNegative
    )

    override fun or(match: Match<T>) = copy(
        matches = matches + match
    )
}
