package f2.dsl.cqrs.filter

import kotlin.js.JsExport

@JsExport
sealed interface Match<T> {
    val isNegative: Boolean

    fun <R> map(transform: (value: T) -> R): Match<R>
    operator fun not(): Match<T>

    infix fun and(match: Match<T>): Match<T> = AndMatch(
        matches = listOf(this, match)
    )

    @Suppress("FunctionNameMinLength") // the boolean operator's own name, paired with `and`
    infix fun or(match: Match<T>): Match<T> = OrMatch(
        matches = listOf(this, match)
    )
}

fun <T> collectionMatchOf(vararg values: T) = CollectionMatch(
    values = values.toSet()
)

fun collectionMatchOfNullable(values: Collection<String>) = CollectionMatch(
    values = values.map { value -> value.takeUnless { it.equals("null", true) } }
)

fun <T> andMatchOf(vararg matches: Match<T>) = AndMatch(
    matches = matches.toList()
)

fun <T> andMatchOfNotNull(vararg matches: Match<T>?): Match<T>? {
    val actualMatches = matches.filterNotNull()
    return when (actualMatches.size) {
        0 -> null
        1 -> actualMatches.first()
        else -> AndMatch(actualMatches)
    }
}

fun <T> orMatchOf(vararg matches: Match<T>) = OrMatch(
    matches = matches.toList()
)

fun <T> orMatchOfNotNull(vararg matches: Match<T>?): Match<T>? {
    val actualMatches = matches.filterNotNull()
    return when (actualMatches.size) {
        0 -> null
        1 -> actualMatches.first()
        else -> OrMatch(actualMatches)
    }
}

fun nullableExactMatchOf(value: String) = ExactMatch(
    value = value.takeUnless { it.equals("null", true) }
)
