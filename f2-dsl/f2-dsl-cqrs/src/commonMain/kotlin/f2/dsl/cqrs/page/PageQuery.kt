package f2.dsl.cqrs.page

import kotlin.js.JsExport
import kotlin.js.JsName
import kotlinx.serialization.Serializable

@Serializable
@JsExport
@JsName("PageQuery")
data class PageQuery(
    override val pagination: OffsetPaginationDTO?,
) : PageQueryDTO
