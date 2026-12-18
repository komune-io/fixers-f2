package registrar

import f2.spring.F2FunctionRegistrar
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.runner.ReactiveWebApplicationContextRunner
import org.springframework.cloud.function.context.FunctionCatalog
import org.springframework.cloud.function.context.catalog.SimpleFunctionRegistry.FunctionInvocationWrapper
import org.springframework.context.ApplicationContext

class SingleFunctionFallbackTest {

    @Test
    fun `an unknown name does not fall back to the only F2 function`() {
        ReactiveWebApplicationContextRunner().withUserConfiguration(SingleF2FunctionBeans::class.java).run { context ->
            assertThat(context.lookup("noSuchRoute")).isNull()
            assertThat(context.lookup("onlyFunction")).isNotNull()
        }
    }

    @Test
    fun `the fallback stays on for the only F2 function when the application turns it on`() {
        ReactiveWebApplicationContextRunner().withUserConfiguration(SingleF2FunctionBeans::class.java)
            .withPropertyValues("${F2FunctionRegistrar.SINGLE_FUNCTION_FALLBACK_PROPERTY}=true")
            .run { context ->
                assertThat(context.lookup("noSuchRoute")?.functionDefinition).isEqualTo("onlyFunction")
            }
    }

    @Test
    fun `without an F2 bean the fallback is Spring Cloud Function's own`() {
        ReactiveWebApplicationContextRunner().withUserConfiguration(SingleRawFunctionBeans::class.java).run { context ->
            assertThat(context.lookup("noSuchRoute")?.functionDefinition).isEqualTo("onlyRawFunction")
        }
    }

    @Test
    fun `an F2 bean the registry refuses leaves Spring Cloud Function's fallback alone`() {
        ReactiveWebApplicationContextRunner()
            .withUserConfiguration(SingleRawFunctionBeans::class.java, SingleF2FunctionBeans::class.java)
            .withPropertyValues("spring.cloud.function.ineligible-definitions=onlyFunction")
            .run { context ->
                assertThat(context.lookup("noSuchRoute")?.functionDefinition).isEqualTo("onlyRawFunction")
            }
    }

    private fun ApplicationContext.lookup(name: String): FunctionInvocationWrapper? =
        getBean(FunctionCatalog::class.java).lookup<FunctionInvocationWrapper?>(name)
}
