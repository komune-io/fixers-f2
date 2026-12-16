package f2.client.ktor.http

import io.ktor.client.request.get
import kotlin.js.Promise

/** An F2 supplier of the server: `invoke(signal?)`. */
@JsExport
class F2JsSupplier<RESPONSE> internal constructor(private val owner: HttpF2JsClient, private val route: String) {
    /** One GET, its results; [signal] aborts the call. */
    fun invoke(signal: AbortSignal? = null): Promise<Array<JsonOf<RESPONSE>>> = owner.call(signal) {
        val client = owner.client
        val headers = owner.headersFor(route)
        val response = client.request { client.httpClient.get("${client.urlBase}/$route") { withHeaders(headers) } }
        client.results(client.checked(response))
    }
}
