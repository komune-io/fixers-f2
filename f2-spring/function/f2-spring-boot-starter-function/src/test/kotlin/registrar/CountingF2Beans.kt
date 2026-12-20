package registrar

import f2.dsl.fnc.F2Consumer
import f2.dsl.fnc.F2Function
import f2.dsl.fnc.F2Supplier
import java.util.concurrent.CompletableFuture
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.toList
import org.springframework.boot.autoconfigure.EnableAutoConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

/**
 * One F2 bean of each shape, each counting its invocations.
 *
 * Its package is not under `f2` on purpose: the Cucumber contexts of this module scan `f2`, and would pick it up.
 */
@Configuration(proxyBeanMethods = false)
@EnableAutoConfiguration
class CountingF2Beans {

    /** How many times [countingFunction] was invoked. */
    val functionCalls = AtomicInteger()

    /** How many times [countingSupplier] was invoked. */
    val supplierCalls = AtomicInteger()

    /** How many times [countingConsumer] was invoked. */
    val consumerCalls = AtomicInteger()

    /** What [countingConsumer] received. */
    val consumed: CompletableFuture<List<String>> = CompletableFuture()

    @Bean
    fun countingFunction(): F2Function<String, String> = F2Function { values ->
        functionCalls.incrementAndGet()
        values.map { it.uppercase() }
    }

    @Bean
    fun countingSupplier(): F2Supplier<String> = F2Supplier {
        supplierCalls.incrementAndGet()
        flowOf("supplied")
    }

    @Bean
    fun countingConsumer(): F2Consumer<String> = F2Consumer { values ->
        consumerCalls.incrementAndGet()
        consumed.complete(values.toList())
    }
}
