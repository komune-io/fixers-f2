package f2.dsl.cqrs.page

import f2.dsl.cqrs.Query
import kotlin.js.JsExport
import kotlin.js.JsName

@JsExport
@JsName("PageQueryDTO")
interface PageQueryDTO : Query {
    val pagination: OffsetPaginationDTO?
}
