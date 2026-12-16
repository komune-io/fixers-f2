package f2.dsl.cqrs.filter

import kotlinx.serialization.Serializable

@Serializable
@Suppress("BooleanPropertyNaming") // wire names, see SortDTO
data class Sort<P: Enum<*>>(
    val property: P,
    val ascending: Boolean,
    val nullsFirst: Boolean
)

inline fun <reified E : Enum<E>> SortDTOBase.toSort() = Sort(
    property = enumValueOf<E>(property),
    ascending = ascending,
    nullsFirst = nullsFirst
)
