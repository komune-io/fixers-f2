package f2.dsl.cqrs.page

import kotlin.js.JsExport
import kotlin.js.JsName
import kotlinx.serialization.Serializable

@Serializable
@JsExport
@JsName("PagePagination")
data class PagePagination(
    override val page: Int?,
    override val size: Int?
): PagePaginationDTO
