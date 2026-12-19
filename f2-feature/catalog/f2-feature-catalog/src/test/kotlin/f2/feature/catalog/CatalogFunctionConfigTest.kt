package f2.feature.catalog

import java.util.function.Consumer
import java.util.function.Function
import java.util.function.Supplier
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`
import org.springframework.cloud.function.context.FunctionCatalog
import org.springframework.cloud.function.context.catalog.SimpleFunctionRegistry.FunctionInvocationWrapper

class CatalogFunctionConfigTest {

    private val functionCatalog = object : FunctionCatalog {
        override fun <T> lookup(
            type: Class<*>?,
            functionDefinition: String?,
            vararg expectedOutputMimeTypes: String?
        ): T? = null

        // The interface's own passes a null array, which this vararg, non-null in Kotlin, refuses.
        override fun <T> lookup(functionDefinition: String?): T? = null

        override fun getNames(type: Class<*>?): Set<String> = when (type) {
            Function::class.java -> setOf("myFunction", "&internalFunction")
            Supplier::class.java -> setOf("mySupplier", "&internalSupplier")
            Consumer::class.java -> setOf("myConsumer", "&internalConsumer")
            else -> emptySet()
        }
    }

    private val config = CatalogFunctionConfig(catalog = functionCatalog)

    // Every name for every kind, as Spring Cloud Function's registry answers once functions are registered with it.
    private val registryCatalog = mock(FunctionCatalog::class.java).also { catalog ->
        val functions = mapOf(
            "myFunction" to wrapper(function = true),
            "mySupplier" to wrapper(supplier = true),
            "myConsumer" to wrapper(consumer = true),
        )
        `when`(catalog.getNames(any())).thenReturn(functions.keys)
        functions.forEach { (name, function) -> `when`(catalog.lookup<Any?>(name)).thenReturn(function) }
    }

    private val registryConfig = CatalogFunctionConfig(catalog = registryCatalog)

    @Test
    fun `catalogFunction should list function names without internal ones`() {
        assertThat(config.catalogFunction()()).containsExactly("myFunction")
    }

    @Test
    fun `catalogSupplier should list supplier names without internal ones`() {
        assertThat(config.catalogSupplier()()).containsExactly("mySupplier")
    }

    @Test
    fun `catalogConsumer should list consumer names without internal ones`() {
        assertThat(config.catalogConsumer()()).containsExactly("myConsumer")
    }

    @Test
    fun `each catalog lists only the registered functions of its kind`() {
        assertThat(registryConfig.catalogFunction()()).containsExactly("myFunction")
        assertThat(registryConfig.catalogSupplier()()).containsExactly("mySupplier")
        assertThat(registryConfig.catalogConsumer()()).containsExactly("myConsumer")
    }

    private fun wrapper(
        function: Boolean = false,
        supplier: Boolean = false,
        consumer: Boolean = false,
    ): FunctionInvocationWrapper = mock(FunctionInvocationWrapper::class.java).also {
        `when`(it.isFunction).thenReturn(function)
        `when`(it.isSupplier).thenReturn(supplier)
        `when`(it.isConsumer).thenReturn(consumer)
    }
}
