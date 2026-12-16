package f2.client.ktor.http

import f2.dsl.cqrs.error.F2ErrorDTO

/**
 * Why a call of [HttpF2JsClient] failed. Its promise rejects with a JS `Error` carrying these fields, read as
 * `Json<HttpF2JsFailure>`: no Kotlin object reaches the caller.
 */
@JsExport
interface HttpF2JsFailure {
    val kind: HttpF2JsFailureKind
    val message: String

    /** The HTTP status of the response, or `null` when none came back. */
    val status: Int?

    /** The error the server answered, for [HttpF2JsFailureKind.F2] only. */
    val error: F2ErrorDTO?

    /** The body the server answered, for [HttpF2JsFailureKind.HTTP] and [HttpF2JsFailureKind.UNREADABLE]. */
    val body: String?
}
