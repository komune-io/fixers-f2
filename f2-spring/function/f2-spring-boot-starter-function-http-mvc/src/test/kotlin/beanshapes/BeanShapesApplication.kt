package beanshapes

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
 * An application with one F2 bean of each shape, each counting its invocations.
 *
 * Its package is not under `f2` on purpose: the Cucumber contexts of this module scan `f2`, and would pick it up.
 */
@Configuration(proxyBeanMethods = false)
@EnableAutoConfiguration
class BeanShapesApplication {

    /** How many times [shapeFunction] was invoked. */
    val functionCalls = AtomicInteger()

    /** How many times [shapeSupplier] was invoked. */
    val supplierCalls = AtomicInteger()

    /** How many times [shapeConsumer] was invoked. */
    val consumerCalls = AtomicInteger()

    /** What [shapeConsumer] received. */
    val consumed: CompletableFuture<List<String>> = CompletableFuture()

    @Bean
    fun shapeFunction(): F2Function<String, String> = F2Function { values ->
        functionCalls.incrementAndGet()
        values.map { it.uppercase() }
    }

    @Bean
    fun shapeSupplier(): F2Supplier<String> = F2Supplier {
        supplierCalls.incrementAndGet()
        flowOf("supplied")
    }

    @Bean
    fun shapeConsumer(): F2Consumer<String> = F2Consumer { values ->
        consumerCalls.incrementAndGet()
        consumed.complete(values.toList())
    }
}
