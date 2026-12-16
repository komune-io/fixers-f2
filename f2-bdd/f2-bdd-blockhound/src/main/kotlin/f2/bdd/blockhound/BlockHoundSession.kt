package f2.bdd.blockhound

import org.junit.platform.launcher.LauncherSession
import org.junit.platform.launcher.LauncherSessionListener
import reactor.blockhound.BlockHound

/**
 * Installs BlockHound once per JUnit session, as soon as this module is on the test runtime classpath.
 * The test JVM needs `-XX:+AllowRedefinitionToAddDeleteMethods` (JDK 13 and later).
 */
class BlockHoundSession : LauncherSessionListener {
    override fun launcherSessionOpened(session: LauncherSession) {
        BlockHound.install(KnownAllowances)
    }
}
