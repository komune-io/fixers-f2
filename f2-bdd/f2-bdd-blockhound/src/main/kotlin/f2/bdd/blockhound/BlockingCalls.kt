package f2.bdd.blockhound

import java.util.concurrent.atomic.AtomicReference
import reactor.blockhound.BlockHound
import reactor.blockhound.BlockingOperationError

/**
 * Thrown, BlockHound's error leaves the library that made the call in whatever state it reached, which can hang
 * every later caller; [RECORD_ONLY] lets the call through instead, and the next [requireNone] fails with it.
 */
object BlockingCalls {
    const val RECORD_ONLY = "f2.blockhound.record-only"

    private val first = AtomicReference<BlockingOperationError?>()

    internal fun report(error: BlockingOperationError) {
        first.compareAndSet(null, error)
        if (!System.getProperty(RECORD_ONLY).toBoolean()) throw error
    }

    fun requireNone() {
        first.getAndSet(null)?.let { error ->
            throw IllegalStateException("A blocking call was made: ${error.message.orEmpty()}", error)
        }
    }
}
