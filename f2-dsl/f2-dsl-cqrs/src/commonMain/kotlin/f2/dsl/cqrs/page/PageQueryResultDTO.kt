package f2.dsl.cqrs.page

import f2.dsl.cqrs.Event
import kotlin.js.JsExport
import kotlin.js.JsName

@JsExport
@JsName("PageQueryResultDTO")
interface PageQueryResultDTO<out OBJECT> : Event, PageDTO<OBJECT> {
    override val total: Int
    override val items: List<OBJECT>
    val pagination: OffsetPaginationDTO?
}
