package f2.dsl.cqrs.exception

import f2.dsl.cqrs.error.F2ErrorDTO
import kotlin.coroutines.ExperimentalStdlibCoroutineSupportApi
import kotlin.coroutines.debug.StackTraceRecoverable

// The `error` field keeps the coroutine stack trace recovery from copying it through a constructor,
// so the copy is explicit, with the original as its cause.
@OptIn(ExperimentalStdlibCoroutineSupportApi::class)
open class F2Exception(
    val error: F2ErrorDTO,
    cause: Throwable? = null
) : RuntimeException(error.message, cause), StackTraceRecoverable<F2Exception> {

    /**
     * A copy of this exception, with this one as its cause, for the coroutine stack trace recovery.
     *
     * A subclass is not copied (`null`): a copy built here would lose its type. A subclass that wants
     * its stack trace recovered overrides this function and returns a copy of its own type.
     */
    override fun copyForStackTraceRecovery(): F2Exception? =
        if (this::class == F2Exception::class) F2Exception(error, this) else null
}
