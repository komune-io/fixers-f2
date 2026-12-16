package f2.client.ktor.http

import kotlin.js.Promise

/**
 * The F2 server at [urlBase], called on the platform's fetch. [headers], when given, is called before each request,
 * and every header it answers is sent with it: a plain object of strings (`Authorization: "Bearer …"`), anything else
 * rejecting the call with a `TypeError` before the request, `Content-Type`, `Content-Length`, `Transfer-Encoding` and
 * `Upgrade` included, which the client writes itself. A provider that rejects rejects the call with its reason.
 */
@JsExport
fun httpF2JsClient(
    urlBase: String,
    headers: (() -> Promise<JsonOf<Map<String, String>>>)? = null,
): HttpF2JsClient = HttpF2JsClient(httpClientBuilderDefault().build(urlBase), headers)
