package f2.dsl.cqrs.exception

import f2.dsl.cqrs.error.F2ErrorDTO

// The coroutine stack trace recovery cannot copy it (the `error` field), and the fix,
// `kotlin.coroutines.debug.StackTraceRecoverable`, is a JVM-only experimental stdlib API this
// common class cannot implement.
@Suppress("MissingStackTraceRecoverable")
open class F2Exception(
    val error: F2ErrorDTO,
    cause: Throwable? = null
) : RuntimeException(error.message, cause)
