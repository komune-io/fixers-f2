package registrar

import f2.spring.F2FunctionAdapter
import f2.spring.F2FunctionRegistrar
import f2.spring.F2SupplierAdapter
import f2.spring.F2SupplierSingleAdapter
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.assertj.core.api.Assertions.catchThrowable
import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.runner.ReactiveWebApplicationContextRunner
import org.springframework.cloud.function.context.FunctionCatalog
import org.springframework.cloud.function.context.FunctionRegistration
import org.springframework.cloud.function.context.catalog.SimpleFunctionRegistry.FunctionInvocationWrapper
import org.springframework.cloud.function.context.config.KotlinLambdaToFunctionAutoConfiguration.KotlinFunctionWrapper
import org.springframework.context.ConfigurableApplicationContext
import reactor.core.publisher.Flux

/**
 * The registrar against the path it takes F2 beans off: Spring Cloud Function's Kotlin lambda detection, which F2
 * vendors as `KotlinLambdaToFunctionAutoConfiguration` and `CoroutinesUtils`. Goes when those vendored copies go.
 */
class KotlinLambdaPathParityTest {

    private val runner = ReactiveWebApplicationContextRunner().withUserConfiguration(RegistrarBeans::class.java)

    @Test
    fun `an F2 bean is registered with the type the Kotlin lambda path derives`() {
        runner.run { context ->
            val registrations = registrations(context)
            KOTLIN_PATH_BEANS.forEach { name ->
                assertThat(registrations.getValue(name).type)
                    .describedAs(name)
                    .isEqualTo(kotlinPath(context, name).functionRegistration.type)
            }
        }
    }

    @Test
    fun `a sub-interface or class bean the Kotlin lambda path cannot register is registered`() {
        runner.run { context ->
            val registrations = registrations(context)
            listOf("decideFunction", "classFunction").forEach { name ->
                assertThatThrownBy { val _ = kotlinPath(context, name).functionRegistration }
                    .describedAs(name)
                    .isInstanceOf(RuntimeException::class.java)
                assertThat(registrations).containsKey(name)
            }
        }
    }

    @Test
    fun `a function answers what the Kotlin lambda path answers`() {
        runner.run { context ->
            val adapter = context.target("aliasFunction") as F2FunctionAdapter
            val expected = (kotlinPath(context, "aliasFunction").apply(Flux.just("a", "b")) as Flux<*>).collected()
            assertThat(adapter.apply(Flux.just("a", "b")).collected()).isEqualTo(expected).containsExactly("A", "B")
        }
    }

    @Test
    fun `a function fails as the Kotlin lambda path fails`() {
        runner.run { context ->
            val adapter = context.target("failingFunction") as F2FunctionAdapter
            val wrapper = kotlinPath(context, "failingFunction")
            val expected = checkNotNull(
                catchThrowable { val _ = (wrapper.apply(Flux.just("x")) as Flux<*>).collected() }
            )
            val actual = checkNotNull(catchThrowable { val _ = adapter.apply(Flux.just("x")).collected() })
            assertThat(actual).isInstanceOf(expected.javaClass)
            assertThat(actual.message).isEqualTo(expected.message).contains("boom: x")
        }
    }

    @Test
    fun `a supplier supplies what the Kotlin lambda path supplies`() {
        runner.run { context ->
            val flow = context.target("flowSupplier") as F2SupplierAdapter
            val single = context.target("singleSupplier") as F2SupplierSingleAdapter
            assertThat(flow.get().collected())
                .isEqualTo((kotlinPath(context, "flowSupplier").get() as Flux<*>).collected())
            assertThat(single.get().collected())
                .isEqualTo((kotlinPath(context, "singleSupplier").get() as Flux<*>).collected())
        }
    }

    // What the registrar registers, recorded apart from the context's registry.
    private fun registrations(context: ConfigurableApplicationContext): Map<String, FunctionRegistration<*>> {
        val registry = RecordingFunctionRegistry()
        F2FunctionRegistrar(context.beanFactory).postProcessAfterInitialization(registry, "recordingFunctionRegistry")
        return registry.registrations
    }

    // The bean as Spring Cloud Function's Kotlin lambda detection wraps it, when nothing registered it.
    private fun kotlinPath(context: ConfigurableApplicationContext, name: String): KotlinFunctionWrapper =
        KotlinFunctionWrapper(context.getBean(name)).also { wrapper ->
            wrapper.setName(name)
            wrapper.setBeanFactory(context.beanFactory)
        }

    private fun ConfigurableApplicationContext.target(name: String): Any =
        getBean(FunctionCatalog::class.java).lookup<FunctionInvocationWrapper>(name).target

    private fun Flux<*>.collected(): List<*> = checkNotNull(collectList().block())

    private companion object {
        val KOTLIN_PATH_BEANS =
            listOf("aliasFunction", "failingFunction", "flowSupplier", "singleSupplier", "flowConsumer")
    }
}
