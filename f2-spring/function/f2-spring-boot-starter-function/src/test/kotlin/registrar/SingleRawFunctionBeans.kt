package registrar

import java.util.function.Function
import org.springframework.boot.autoconfigure.EnableAutoConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

/**
 * Exactly one plain `java.util.function.Function` bean and no F2 bean: Spring Cloud Function's own behaviour applies.
 *
 * Its package is not under `f2` on purpose: the Cucumber contexts of this module scan `f2`, and would pick it up.
 */
@Configuration(proxyBeanMethods = false)
@EnableAutoConfiguration
class SingleRawFunctionBeans {

    @Bean
    fun onlyRawFunction(): Function<String, String> = Function { value -> value.uppercase() }
}
