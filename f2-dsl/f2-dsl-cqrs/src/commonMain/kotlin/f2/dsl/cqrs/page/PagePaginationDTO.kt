package f2.dsl.cqrs.page

import kotlin.js.JsExport
import kotlin.js.JsName

@JsExport
@JsName("PagePaginationDTO")
interface PagePaginationDTO: Pagination {
    val page: Int?
    val size: Int?
}
