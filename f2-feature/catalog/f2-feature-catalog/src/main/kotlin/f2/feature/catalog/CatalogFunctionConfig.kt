package f2.feature.catalog

import java.util.function.Consumer
import java.util.function.Function
import java.util.function.Supplier
import org.springframework.cloud.function.context.FunctionCatalog
import org.springframework.cloud.function.context.catalog.SimpleFunctionRegistry.FunctionInvocationWrapper
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class CatalogFunctionConfig(
    private val catalog: FunctionCatalog,
) {

    @Bean
    fun catalogFunction(): () -> Array<String> = { names(Function::class.java) }

    @Bean
    fun catalogSupplier(): () -> Array<String> = { names(Supplier::class.java) }

    @Bean
    fun catalogConsumer(): () -> Array<String> = { names(Consumer::class.java) }

    private fun names(type: Class<*>): Array<String> =
        catalog.getNames(type)
            .filter { !it.startsWith("&") }
            .filter { isOfKind(it, type) }
            .toTypedArray()

    // The catalog's names for a kind hold every function registered with it, whatever their kind, the F2 beans
    // among them: each is looked up for its own kind. A name the catalog does not describe is kept.
    private fun isOfKind(name: String, type: Class<*>): Boolean {
        // Any type and no expected output types: an empty array, not the null the catalog's shorter lookups pass.
        val anyType: Class<*>? = null
        val function = catalog.lookup<Any?>(anyType, name, *emptyArray<String>()) as? FunctionInvocationWrapper
            ?: return true
        return when (type) {
            Supplier::class.java -> function.isSupplier
            Consumer::class.java -> function.isConsumer
            else -> function.isFunction
        }
    }
}
