package registrar

import f2.spring.F2ConsumerAdapter
import f2.spring.F2FunctionAdapter
import f2.spring.F2SupplierAdapter
import f2.spring.F2SupplierSingleAdapter
import java.lang.reflect.Type
import java.util.concurrent.TimeUnit
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.runner.ReactiveWebApplicationContextRunner
import org.springframework.cloud.function.context.FunctionCatalog
import org.springframework.cloud.function.context.FunctionRegistry
import org.springframework.cloud.function.context.catalog.SimpleFunctionRegistry.FunctionInvocationWrapper
import org.springframework.context.ApplicationContext
import org.springframework.context.annotation.AnnotationConfigApplicationContext
import reactor.core.publisher.Flux

class F2FunctionRegistrarTest {

    private val runner = ReactiveWebApplicationContextRunner().withUserConfiguration(RegistrarBeans::class.java)

    @Test
    fun `every F2 bean is in the registry before anything looks it up`() {
        runner.run { context ->
            val names = context.getBean(FunctionRegistry::class.java).getNames(null)
            assertThat(names).containsAll(RegistrarBeans.F2_BEANS)
        }
    }

    @Test
    fun `an F2 bean of a parent context is registered too`() {
        AnnotationConfigApplicationContext(ParentF2Beans::class.java).use { parent ->
            runner.withParent(parent).run { context ->
                val function = context.lookup("parentFunction")
                assertThat(function.target).isInstanceOf(F2FunctionAdapter::class.java)
                assertThat(function.applyTo("A")).containsExactly("a")
            }
        }
    }

    @Test
    fun `a function declared through a typealias is called through its F2 adapter`() {
        runner.run { context ->
            val function = context.lookup("aliasFunction")
            assertThat(function.target).isInstanceOf(F2FunctionAdapter::class.java)
            assertThat(function.itemTypes()).containsExactly(String::class.java, String::class.java)
            assertThat(function.applyTo("a", "b")).containsExactly("A", "B")
        }
    }

    @Test
    fun `a function declared through a sub-interface has the types its declaration resolves`() {
        runner.run { context ->
            val function = context.lookup("decideFunction")
            assertThat(function.target).isInstanceOf(F2FunctionAdapter::class.java)
            assertThat(function.itemTypes()).containsExactly(String::class.java, Int::class.javaObjectType)
            assertThat(function.applyTo("ab", "abc")).containsExactly(2, 3)
        }
    }

    @Test
    fun `a sub-interface type variable nested in a type argument is resolved too`() {
        runner.run { context ->
            val function = context.lookup("batchFunction")
            assertThat(function.itemTypes().map { it.typeName })
                .containsExactly("java.util.List<java.lang.String>", "java.util.List<java.lang.String>")
        }
    }

    @Test
    fun `a function declared through its class has the types the class implements`() {
        runner.run { context ->
            val function = context.lookup("classFunction")
            assertThat(function.target).isInstanceOf(F2FunctionAdapter::class.java)
            assertThat(function.itemTypes()).containsExactly(String::class.java, String::class.java)
            assertThat(function.applyTo("ab")).containsExactly("ba")
        }
    }

    @Test
    fun `an error the function raises reaches its caller`() {
        runner.run { context ->
            val function = context.lookup("failingFunction")
            assertThatThrownBy { val _ = function.applyTo("x") }.hasStackTraceContaining("boom: x")
        }
    }

    @Test
    fun `a supplier is called through its F2 adapter`() {
        runner.run { context ->
            val supplier = context.lookup("flowSupplier")
            assertThat(supplier.target).isInstanceOf(F2SupplierAdapter::class.java)
            assertThat(supplier.isSupplier).isTrue()
            assertThat(supplier.getItemType(supplier.outputType)).isEqualTo(String::class.java)
            assertThat(supplier.supplied()).containsExactly("a", "b")
        }
    }

    @Test
    fun `a single supplier supplies its one value`() {
        runner.run { context ->
            val supplier = context.lookup("singleSupplier")
            assertThat(supplier.target).isInstanceOf(F2SupplierSingleAdapter::class.java)
            assertThat(supplier.isSupplier).isTrue()
            assertThat(supplier.getItemType(supplier.outputType)).isEqualTo(String::class.java)
            assertThat(supplier.supplied()).containsExactly("single")
        }
    }

    @Test
    fun `a consumer receives what it is given`() {
        runner.run { context ->
            val consumer = context.lookup("flowConsumer")
            assertThat(consumer.target).isInstanceOf(F2ConsumerAdapter::class.java)
            assertThat(consumer.isConsumer).isTrue()
            assertThat(consumer.getItemType(consumer.inputType)).isEqualTo(String::class.java)

            consumer.apply(Flux.just("x", "y"))

            val consumed = context.getBean(RegistrarBeans::class.java).consumed
            assertThat(consumed.get(CONSUMED_TIMEOUT_SECONDS, TimeUnit.SECONDS)).containsExactly("x", "y")
        }
    }

    private fun ApplicationContext.lookup(name: String): FunctionInvocationWrapper =
        getBean(FunctionCatalog::class.java).lookup(name)

    private fun FunctionInvocationWrapper.itemTypes(): List<Type> =
        listOf(getItemType(inputType), getItemType(outputType))

    private fun FunctionInvocationWrapper.applyTo(vararg values: String): List<*> =
        checkNotNull((apply(Flux.fromArray(values)) as Flux<*>).collectList().block())

    private fun FunctionInvocationWrapper.supplied(): List<*> =
        checkNotNull((get() as Flux<*>).collectList().block())

    private companion object {
        const val CONSUMED_TIMEOUT_SECONDS = 5L
    }
}
