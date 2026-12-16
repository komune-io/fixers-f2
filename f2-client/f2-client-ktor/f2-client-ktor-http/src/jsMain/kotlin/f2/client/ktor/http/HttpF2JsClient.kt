package f2.client.ktor.http

import kotlin.coroutines.cancellation.CancellationException
import kotlin.js.Promise
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * The F2 server at a URL, as JS calls it: each function is an object whose `invoke` takes an array of JSON
 * messages and an optional `AbortSignal`, and returns a promise of the JSON results, no Kotlin value in between. A
 * message is written with JSON.stringify and a result read with JSON.parse, so the messages are an array of plain
 * JSON: an array, without cycle, of plain objects, arrays and primitives; anything else rejects with a `TypeError`
 * before any request, as does a number that is not finite. A failed call rejects with an `HttpF2JsFailure`; a call
 * aborted by its signal with the signal's reason, as `fetch` does, unless the client is closed: `CLOSED` wins. Every
 * call settles once.
 */
@JsExport
class HttpF2JsClient internal constructor(
    internal val client: HttpF2Client,
    private val headers: (() -> Promise<JsonOf<Map<String, String>>>)? = null,
) {
    private val scope = CoroutineScope(SupervisorJob())
    private var isClosed = false

    /** The function at [route]: one POST of every message, its results. */
    fun <QUERY, RESPONSE> function(route: String): F2JsFunction<QUERY, RESPONSE> = F2JsFunction(this, route)

    /** The supplier at [route]: one GET, its results. */
    fun <RESPONSE> supplier(route: String): F2JsSupplier<RESPONSE> = F2JsSupplier(this, route)

    /** The consumer at [route]: one POST of every message. */
    fun <QUERY> consumer(route: String): F2JsConsumer<QUERY> = F2JsConsumer(this, route)

    /** Ends every pending call, which rejects as `CLOSED`, and releases the connections; later calls reject alike. */
    fun close() {
        isClosed = true
        scope.cancel()
        client.httpClient.close()
    }

    // Settles once, whatever ends the job: its result, a prepared rejection, any other failure, a cancellation.
    internal fun <T> call(signal: AbortSignal?, block: suspend () -> T): Promise<T> = Promise { resolve, reject ->
        val settle = Settle(resolve, reject)
        when {
            isClosed -> {
                settle.reject(closed())
            }
            signal?.aborted == true -> {
                settle.reject(signal.reason)
            }
            else -> {
                val job = scope.launch { settle.resolveWith(block) }
                val abort = { job.cancel() }
                signal?.addEventListener("abort", abort, js("({ once: true })"))
                job.invokeOnCompletion { cause ->
                    signal?.removeEventListener("abort", abort)
                    when {
                        cause == null -> Unit
                        cause !is CancellationException -> settle.reject(unexpected(cause))
                        isClosed -> settle.reject(closed())
                        signal?.aborted == true -> settle.reject(signal.reason)
                        else -> settle.reject(failure(HttpF2JsFailureKind.NETWORK, "The call was cancelled"))
                    }
                }
            }
        }
    }

    private fun closed(): Throwable = failure(HttpF2JsFailureKind.CLOSED, "The client is closed")

    // What the provider answers for this request, checked: a rejection of it rejects the call with its reason.
    internal suspend fun headersFor(route: String): List<Pair<String, String>> {
        val provider = headers ?: return emptyList()
        val provided: dynamic = suspendCancellableCoroutine { continuation ->
            // Through a resolved promise: a provider that throws, or answers no promise, settles the same way.
            val _ = Promise.resolve(Unit).then { provider() }.then(
                { value -> continuation.resume(value) },
                { reason -> continuation.resumeWithException(Rejection(reason)) },
            )
        }
        return checkedHeaders(route, provided)
    }
}
