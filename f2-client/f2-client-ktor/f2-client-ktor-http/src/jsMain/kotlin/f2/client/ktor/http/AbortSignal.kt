package f2.client.ktor.http

/** The platform's `AbortSignal` (the DOM's, Node's), what a call reads of it. */
external interface AbortSignal {
    val aborted: Boolean
    val reason: dynamic
    fun addEventListener(type: String, listener: () -> Unit, options: dynamic)
    fun removeEventListener(type: String, listener: () -> Unit)
}
