package f2.dsl.cqrs.page

import kotlin.js.JsExport
import kotlin.js.JsName
import kotlinx.serialization.Serializable

@Serializable
@JsExport
@JsName("PageQueryResult")
data class PageQueryResult<out OBJECT>(
    override val pagination: OffsetPagination?,
    override val total: Int,
    override val items: List<OBJECT>,
) : PageQueryResultDTO<OBJECT>
