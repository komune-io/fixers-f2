package f2.spring

import java.lang.reflect.InvocationTargetException
import org.springframework.cloud.function.context.catalog.SimpleFunctionRegistry

/**
 * Reflective handle on a copy of [VendoredPatchVerifier] re-defined by [ShadowedRegistryClassLoader], so that it
 * resolves `SimpleFunctionRegistry` to a stub instead of the one on the test classpath.
 *
 * @param withMarker whether the stub declares [VendoredPatchVerifier.MARKER_FIELD], i.e. stands for F2's vendored
 * copy (`true`) or for the upstream one (`false`).
 * @param registryLocation code source the stub is loaded from, `null` for a class with no known location.
 */
internal class IsolatedVerifier(withMarker: Boolean, registryLocation: String? = UPSTREAM_JAR) {

    private val type = ShadowedRegistryClassLoader(registryStub(withMarker), registryLocation)
        .loadClass(VERIFIER_CLASS_NAME)
    private val instance = type.getField("INSTANCE").get(null)

    fun call(method: String): Any? = try {
        type.getMethod(method).invoke(instance)
    } catch (e: InvocationTargetException) {
        throw e.targetException
    }
}
