package registrar

import f2.dsl.fnc.F2Consumer
import f2.dsl.fnc.F2Function
import f2.dsl.fnc.F2Supplier
import f2.dsl.fnc.F2SupplierSingle
import f2.dsl.fnc.f2Function
import f2.dsl.fnc.f2Supplier
import f2.dsl.fnc.f2SupplierSingle
import java.util.concurrent.CompletableFuture
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.toList
import org.springframework.boot.autoconfigure.EnableAutoConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

/** A typealias over an F2 type, as the contracts of connect-im declare their functions. */
typealias UppercaseFunction = F2Function<String, String>

/**
 * One F2 bean of each shape the registrar registers.
 *
 * Its package is not under `f2` on purpose: the Cucumber contexts of this module scan `f2`, and would pick it up.
 */
@Configuration(proxyBeanMethods = false)
@EnableAutoConfiguration
class RegistrarBeans {

    /** What [flowConsumer] received. */
    val consumed: CompletableFuture<List<String>> = CompletableFuture()

    @Bean
    fun aliasFunction(): UppercaseFunction = f2Function { value -> value.uppercase() }

    @Bean
    fun decideFunction(): RegistrarDecide<String, Int> = RegistrarDecide { values -> values.map { it.length } }

    @Bean
    fun batchFunction(): RegistrarBatch<String> = RegistrarBatch { batches -> batches.map { it.reversed() } }

    @Bean
    fun classFunction(): ReverseFunction = ReverseFunction()

    @Bean
    fun failingFunction(): F2Function<String, String> = f2Function { value -> error("boom: $value") }

    @Bean
    fun flowSupplier(): F2Supplier<String> = f2Supplier { flowOf("a", "b") }

    @Bean
    fun singleSupplier(): F2SupplierSingle<String> = f2SupplierSingle { "single" }

    @Bean
    fun flowConsumer(): F2Consumer<String> = F2Consumer { values -> consumed.complete(values.toList()) }

    companion object {
        val F2_BEANS = listOf(
            "aliasFunction",
            "decideFunction",
            "batchFunction",
            "classFunction",
            "failingFunction",
            "flowSupplier",
            "singleSupplier",
            "flowConsumer",
        )
    }
}
