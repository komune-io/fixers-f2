package f2.dsl.cqrs.page

import kotlin.js.JsExport
import kotlin.js.JsName
import kotlinx.serialization.Serializable

@Serializable
@JsExport
@JsName("OffsetPagination")
data class OffsetPagination(
    override val offset: Int,
    override val limit: Int,
) : OffsetPaginationDTO
