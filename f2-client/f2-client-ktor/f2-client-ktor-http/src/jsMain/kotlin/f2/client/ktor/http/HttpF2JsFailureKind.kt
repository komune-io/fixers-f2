package f2.client.ktor.http

/** What failed. */
@JsExport
enum class HttpF2JsFailureKind {
    /** An error status whose body is a JSON error object: [HttpF2JsFailure.error] is that F2 error. */
    F2,

    /** An error status whose body is text or empty: [HttpF2JsFailure.body] is that text. */
    HTTP,

    /** No response, or none read whole: the server is unreachable, or the connection broke. */
    NETWORK,

    /** A success status whose body is no JSON. */
    UNREADABLE,

    /** The client was closed before the call ended. */
    CLOSED,
}
