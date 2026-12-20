package registrar

import f2.spring.F2ConsumerAdapter
import f2.spring.F2FunctionAdapter
import f2.spring.F2SupplierAdapter
import java.util.concurrent.TimeUnit
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.runner.ReactiveWebApplicationContextRunner
import org.springframework.cloud.function.context.FunctionCatalog
import org.springframework.cloud.function.context.catalog.SimpleFunctionRegistry.FunctionInvocationWrapper
import org.springframework.cloud.function.context.config.KotlinLambdaToFunctionAutoConfiguration
import org.springframework.context.ApplicationContext
import reactor.core.publisher.Flux

/**
 * F2 beans run on Spring Cloud Function's own Kotlin classes: F2 no longer ships copies of
 * `KotlinLambdaToFunctionAutoConfiguration` or `CoroutinesUtils`. Its Kotlin lambda path does not wrap an F2 bean,
 * which the registrar registered first: each one is called once, through its F2 adapter.
 */
class UpstreamKotlinPathTest {

    private val runner = ReactiveWebApplicationContextRunner().withUserConfiguration(CountingF2Beans::class.java)

    @Test
    fun `the Kotlin lambda classes are Spring Cloud Function's own`() {
        assertThat(KotlinLambdaToFunctionAutoConfiguration::class.java.loadedFrom()).contains(UPSTREAM_JAR)
        assertThat(Class.forName(UPSTREAM_COROUTINES_UTILS).loadedFrom()).contains(UPSTREAM_JAR)
    }

    @Test
    fun `a function is called once, through its F2 adapter`() {
        runner.run { context ->
            val function = context.lookup("countingFunction")
            assertThat(function.target).isInstanceOf(F2FunctionAdapter::class.java)

            val result = (function.apply(Flux.just("a")) as Flux<*>).collectList().block()

            assertThat(result).containsExactly("A")
            assertThat(context.getBean(CountingF2Beans::class.java).functionCalls).hasValue(1)
        }
    }

    @Test
    fun `a supplier is called once, through its F2 adapter`() {
        runner.run { context ->
            val supplier = context.lookup("countingSupplier")
            assertThat(supplier.target).isInstanceOf(F2SupplierAdapter::class.java)

            val result = (supplier.get() as Flux<*>).collectList().block()

            assertThat(result).containsExactly("supplied")
            assertThat(context.getBean(CountingF2Beans::class.java).supplierCalls).hasValue(1)
        }
    }

    @Test
    fun `a consumer is called once, through its F2 adapter`() {
        runner.run { context ->
            val consumer = context.lookup("countingConsumer")
            assertThat(consumer.target).isInstanceOf(F2ConsumerAdapter::class.java)

            consumer.apply(Flux.just("x"))

            val beans = context.getBean(CountingF2Beans::class.java)
            assertThat(beans.consumed.get(TIMEOUT_SECONDS, TimeUnit.SECONDS)).containsExactly("x")
            assertThat(beans.consumerCalls).hasValue(1)
        }
    }

    private fun ApplicationContext.lookup(name: String): FunctionInvocationWrapper =
        getBean(FunctionCatalog::class.java).lookup(name)

    private fun Class<*>.loadedFrom(): String = protectionDomain.codeSource.location.toString()

    private companion object {
        const val UPSTREAM_JAR = "spring-cloud-function-context"
        const val UPSTREAM_COROUTINES_UTILS = "org.springframework.cloud.function.context.config.CoroutinesUtilsKt"
        const val TIMEOUT_SECONDS = 5L
    }
}
