package f2.dsl.cqrs.filter

data class StringMatch(
    val value: String,
    val condition: StringMatchCondition,
    val isCaseSensitive: Boolean = false,
    override val isNegative: Boolean = false
): Match<String> {
    override fun toString() = when (condition) {
        StringMatchCondition.EXACT -> pattern()
        StringMatchCondition.STARTS_WITH -> pattern(suffix = "%")
        StringMatchCondition.ENDS_WITH -> pattern(prefix = "%")
        StringMatchCondition.CONTAINS -> pattern(prefix = "%", suffix = "%")
    }

    override fun <R> map(transform: (value: String) -> R): Match<R> {
        val newValue = transform(value)

        return if (newValue is String) {
            @Suppress("UNCHECKED_CAST") // newValue is a String: R is String, erased
            copy(value = newValue) as Match<R>
        } else {
            ExactMatch(
                value = newValue,
                isNegative = isNegative
            )
        }
    }

    override fun not() = copy(isNegative = !isNegative)
}

private fun StringMatch.pattern(prefix: String = "", suffix: String = "") = "$prefix${value.trim()}$suffix"
