package f2.client.ktor.http

import kotlin.js.Promise

/** An F2 function of the server: `invoke(msgs, signal?)`. */
@JsExport
class F2JsFunction<QUERY, RESPONSE> internal constructor(private val owner: HttpF2JsClient, private val route: String) {
    /** One POST of every message, its results; [signal] aborts the call. */
    fun invoke(msgs: Array<JsonOf<QUERY>>, signal: AbortSignal? = null): Promise<Array<JsonOf<RESPONSE>>> =
        owner.call(signal) {
            val client = owner.client
            client.results(client.checked(client.postAll(route, msgs) { owner.headersFor(route) }))
        }
}
