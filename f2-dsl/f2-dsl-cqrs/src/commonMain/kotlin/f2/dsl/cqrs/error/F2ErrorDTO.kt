package f2.dsl.cqrs.error

import f2.dsl.cqrs.Problem
import kotlin.js.JsExport
import kotlin.js.JsName

/**
 * An error, as a caller receives it.
 *
 * [code] is the HTTP status. [refusal] says whether the error was written for the caller: a refusal names the
 * rule the request broke, and only a refusal discloses the [message] and its own values. Any other error is an
 * internal failure whose message stays on the server.
 */
@JsExport
@JsName("F2ErrorDTO")
interface F2ErrorDTO: Problem {
    /** The id the server gave this error, or `null`: an error body carries none, and a client never invents one. */
    val id: String?
    val timestamp: String
    val code: Int
    val requestId: String?
    val message: String

    /**
     * The rule the request broke, or `null` when the error is not a refusal — on the server and in a client alike;
     * [refusalCode] is then the meaning of its status ([HttpRefusal]), the code its error body carries.
     */
    val refusal: F2RefusalDTO?
}
