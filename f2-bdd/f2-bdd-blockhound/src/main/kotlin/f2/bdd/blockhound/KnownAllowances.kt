package f2.bdd.blockhound

import reactor.blockhound.BlockHound
import reactor.blockhound.BlockingMethod
import reactor.blockhound.BlockingOperationError
import reactor.blockhound.integration.BlockHoundIntegration

/** Blocking calls that are safe on a non-blocking thread, found in Kotlin, the JDK and Lettuce. */
object KnownAllowances : BlockHoundIntegration {
    override fun applyTo(builder: BlockHound.Builder) {
        // read once per JVM
        builder.allowBlockingCallsInside(
            "kotlin.reflect.jvm.internal.impl.builtins.KotlinBuiltIns",
            "createBuiltInsModule",
        )
        // cached after the first read
        builder.allowBlockingCallsInside("java.util.ResourceBundle", "getBundle")
        // /dev/urandom never waits
        builder.allowBlockingCallsInside("sun.security.provider.NativePRNG\$RandomIO", "implNextBytes")
        // Lettuce's write lock, held for a counter update or a channel (de)activation
        builder.allowBlockingCallsInside("io.lettuce.core.protocol.SharedLock", "incrementWriters")
        builder.allowBlockingCallsInside("io.lettuce.core.protocol.SharedLock", "doExclusive")
        builder.blockingMethodCallback { method -> BlockingCalls.report(blockingCall(method)) }
    }
}

// BlockHound's own error, its trace starting at the blocking method rather than in BlockHound.
private fun blockingCall(method: BlockingMethod) = BlockingOperationError(method).apply {
    val probe = stackTrace.indexOfFirst {
        it.className == "reactor.blockhound.BlockHoundRuntime" && it.methodName == "checkBlocking"
    }
    if (probe >= 0) stackTrace = stackTrace.copyOfRange(fromIndex = probe + 1, toIndex = stackTrace.size)
}
