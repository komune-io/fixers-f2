package f2.dsl.cqrs.page

import kotlin.js.JsExport
import kotlin.js.JsName

@JsExport
@JsName("OffsetPaginationDTO")
interface OffsetPaginationDTO: Pagination {
    val offset: Int
    val limit: Int
}
