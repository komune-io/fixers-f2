package f2.dsl.cqrs.error

import kotlin.js.JsExport
import kotlin.js.JsName

/** The rule a request broke, with the values a caller words it from. */
@JsExport
@JsName("F2RefusalDTO")
interface F2RefusalDTO {
    /**
     * The rule, as `<domain>.<NAME>`: a stable code a caller tells two errors apart by, and never reused for
     * another meaning.
     */
    val code: String

    /**
     * The values the refusal names — an alias, a file name, the field a body could not be read at — for a caller
     * to word it itself. They are the caller's own values.
     */
    val parameters: Map<String, String>

    /** The objects whose citing keeps the refused one alive, by name. */
    val citers: List<String>
}
