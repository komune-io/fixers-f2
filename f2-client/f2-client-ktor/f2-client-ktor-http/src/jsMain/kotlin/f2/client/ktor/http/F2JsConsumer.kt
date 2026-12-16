package f2.client.ktor.http

import kotlin.js.Promise

/** An F2 consumer of the server: `invoke(msgs, signal?)`. */
@JsExport
class F2JsConsumer<QUERY> internal constructor(private val owner: HttpF2JsClient, private val route: String) {
    /** One POST of every message; [signal] aborts the call. */
    fun invoke(msgs: Array<JsonOf<QUERY>>, signal: AbortSignal? = null): Promise<Unit> =
        // A promise of Unit would resolve to Kotlin's Unit object, where a `Promise<void>` holds undefined.
        owner.call<dynamic>(signal) {
            val _ = owner.client.checked(owner.client.postAll(route, msgs) { owner.headersFor(route) })
            undefined
        }.unsafeCast<Promise<Unit>>()
}
