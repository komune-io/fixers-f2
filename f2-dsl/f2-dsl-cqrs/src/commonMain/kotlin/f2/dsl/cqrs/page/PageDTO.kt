package f2.dsl.cqrs.page

import kotlin.js.JsExport
import kotlin.js.JsName

@JsExport
@JsName("PageDTO")
interface PageDTO<out OBJECT> {
    val total: Int
    val items: List<OBJECT>
}
