package f2.spring

import java.net.URI
import java.security.CodeSource
import java.security.ProtectionDomain
import java.security.cert.Certificate
import org.springframework.cloud.function.context.catalog.SimpleFunctionRegistry

/**
 * Reproduces the "upstream jar won the classpath ordering" scenario the verifier guards against: it re-defines
 * [VendoredPatchVerifier] against the supplied `SimpleFunctionRegistry` bytes and delegates everything else to
 * the regular test class loader.
 */
internal class ShadowedRegistryClassLoader(
    private val registryBytes: ByteArray,
    registryLocation: String?
) : ClassLoader(VendoredPatchVerifierTest::class.java.classLoader) {

    private val registryDomain = registryLocation?.let { location ->
        ProtectionDomain(CodeSource(URI(location).toURL(), null as Array<Certificate>?), null)
    }

    override fun loadClass(name: String, resolve: Boolean): Class<*> {
        val shadowed = findLoadedClass(name) ?: shadowedDefinitionOf(name)?.let { (bytes, domain) ->
            defineClass(name, bytes, 0, bytes.size, domain)
        }
        if (shadowed != null && resolve) {
            resolveClass(shadowed)
        }
        return shadowed ?: super.loadClass(name, resolve)
    }

    private fun shadowedDefinitionOf(name: String): Pair<ByteArray, ProtectionDomain?>? = when (name) {
        REGISTRY_CLASS_NAME -> registryBytes to registryDomain
        // Re-defined with the test's own protection domain: a class without a code source location would be
        // skipped by the coverage agent, hiding the very branches these tests exercise.
        VERIFIER_CLASS_NAME -> classFileOf(name) to VendoredPatchVerifierTest::class.java.protectionDomain
        else -> null
    }

    private fun classFileOf(name: String): ByteArray {
        val path = "${name.replace(oldChar = '.', newChar = '/')}.class"
        val stream = checkNotNull(parent.getResourceAsStream(path)) { "Cannot locate class file $path" }
        return stream.use { it.readBytes() }
    }
}
