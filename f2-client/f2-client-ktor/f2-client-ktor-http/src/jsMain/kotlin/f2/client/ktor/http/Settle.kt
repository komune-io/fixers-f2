package f2.client.ktor.http

import kotlin.coroutines.cancellation.CancellationException

/** A promise's two ends, used once: the first outcome wins and the others are dropped. */
internal class Settle<T>(private val onResolve: (T) -> Unit, private val onReject: (Throwable) -> Unit) {
    private var isSettled = false

    fun reject(reason: dynamic) {
        if (isSettled) return
        isSettled = true
        onReject(reason.unsafeCast<Throwable>())
    }

    // Any failure of the block settles the promise; only a cancellation is left to the job's completion.
    @Suppress("TooGenericExceptionCaught") // a defect of the client must reject the promise, not leave it pending
    suspend fun resolveWith(block: suspend () -> T) {
        try {
            val value = block()
            if (!isSettled) {
                isSettled = true
                onResolve(value)
            }
        } catch (e: Rejection) {
            reject(e.value)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            reject(unexpected(e))
        }
    }
}
