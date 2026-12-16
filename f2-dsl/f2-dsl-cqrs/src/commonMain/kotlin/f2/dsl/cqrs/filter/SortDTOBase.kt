package f2.dsl.cqrs.filter

import kotlinx.serialization.Serializable

@Serializable
@Suppress("BooleanPropertyNaming") // wire names, see SortDTO
data class SortDTOBase(
    override val property: String,
    override val ascending: Boolean,
    override val nullsFirst: Boolean
): SortDTO
