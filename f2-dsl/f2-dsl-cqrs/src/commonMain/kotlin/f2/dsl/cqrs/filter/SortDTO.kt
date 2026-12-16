package f2.dsl.cqrs.filter

import kotlin.js.JsExport
import kotlin.js.JsName

// `ascending` and `nullsFirst` are wire names: kotlinx, Jackson and a JS caller's object all read and write the
// property name, and a client of an earlier F2 sends these. An `is` prefix would change the JSON.
@JsExport
@JsName("SortDTO")
@Suppress("BooleanPropertyNaming") // wire names, see above
interface SortDTO {
    val property: String
    val ascending: Boolean
    val nullsFirst: Boolean?
}
