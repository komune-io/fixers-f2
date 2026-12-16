package f2.client.ktor.http

/** A failure prepared as the JS value the caller receives. */
internal class Rejection(val value: dynamic, cause: Throwable? = null) : Exception(cause)
