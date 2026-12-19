package registrar

import f2.dsl.fnc.F2Function
import f2.dsl.fnc.f2Function
import org.springframework.cloud.function.context.FunctionProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

/**
 * A registry of the application's own, which does not count its functions, beside one F2 bean.
 *
 * Its package is not under `f2` on purpose: the Cucumber contexts of this module scan `f2`, and would pick it up.
 */
@Configuration(proxyBeanMethods = false)
class CustomRegistryBeans {

    @Bean
    fun registry(): RecordingFunctionRegistry = RecordingFunctionRegistry()

    @Bean
    fun functionProperties(): FunctionProperties = FunctionProperties()

    @Bean
    fun onlyFunction(): F2Function<String, String> = f2Function { value -> value.uppercase() }
}
