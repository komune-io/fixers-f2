package registrar

import f2.dsl.fnc.F2Function
import f2.spring.F2FunctionRegistrarAutoConfiguration
import java.util.function.Supplier
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.springframework.beans.factory.config.BeanDefinitionCustomizer
import org.springframework.beans.factory.support.AbstractBeanDefinition
import org.springframework.boot.autoconfigure.AutoConfigurations
import org.springframework.boot.test.context.runner.ApplicationContextRunner
import org.springframework.boot.test.system.CapturedOutput
import org.springframework.boot.test.system.OutputCaptureExtension
import org.springframework.cloud.function.context.FunctionProperties
import org.springframework.context.ApplicationContext
import org.springframework.core.type.AnnotationMetadata

@ExtendWith(OutputCaptureExtension::class)
class F2FunctionRegistrarRobustnessTest {

    private val runner = ApplicationContextRunner()
        .withConfiguration(AutoConfigurations.of(F2FunctionRegistrarAutoConfiguration::class.java))
        .withUserConfiguration(CustomRegistryBeans::class.java)

    @Test
    fun `a registry that does not count its functions gets the F2 beans and loses its fallback`() {
        runner.run { context ->
            assertThat(context).hasNotFailed()
            assertThat(context.registered()).containsExactly(ONLY_FUNCTION)
            assertThat(context.getBean(FunctionProperties::class.java).isSingleFunctionFallbackEnabled).isFalse()
        }
    }

    @Test
    fun `an F2 bean whose type cannot be resolved is skipped with a warning`(output: CapturedOutput) {
        runner
            .withBean(
                "unresolvable",
                F2Function::class.java,
                Supplier<F2Function<*, *>> { F2Function<String, String> { values -> values } },
                BeanDefinitionCustomizer { definition ->
                    (definition as AbstractBeanDefinition).source = mismatchedFactoryMethod()
                },
            )
            .run { context ->
                assertThat(context).hasNotFailed()
                assertThat(context.registered()).containsExactly(ONLY_FUNCTION)
                assertThat(output).contains("F2 bean 'unresolvable' is not registered")
            }
    }

    @Test
    fun `an F2 bean whose definition does not declare its type is reported`(output: CapturedOutput) {
        runner
            // Created after the registry: created before, its instance would show its F2 type, and it would be
            // registered.
            .withBean(
                "untyped",
                Any::class.java,
                Supplier<Any> { F2Function<String, String> { values -> values } },
                BeanDefinitionCustomizer { definition -> definition.setDependsOn("registry") },
            )
            .run { context ->
                assertThat(context).hasNotFailed()
                assertThat(context.registered()).containsExactly(ONLY_FUNCTION)
                assertThat(output).contains("F2 beans [untyped] are not registered")
            }
    }

    private fun ApplicationContext.registered(): Set<String> =
        getBean(RecordingFunctionRegistry::class.java).registrations.keys

    // A method as the bean definition's source, as a @Bean method is for its bean's: not the bean's factory method,
    // so the type read from it cannot be resolved.
    private fun mismatchedFactoryMethod() =
        AnnotationMetadata.introspect(MismatchedFactory::class.java).declaredMethods.single { it.methodName == "take" }

    private companion object {
        const val ONLY_FUNCTION = "onlyFunction"
    }
}
