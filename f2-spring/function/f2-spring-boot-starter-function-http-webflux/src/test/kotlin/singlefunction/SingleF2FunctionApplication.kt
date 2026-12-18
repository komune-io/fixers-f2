package singlefunction

import f2.dsl.fnc.F2Function
import f2.dsl.fnc.f2Function
import org.springframework.boot.autoconfigure.EnableAutoConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

/**
 * An application with exactly one F2 bean: the shape Spring Cloud Function's single function fallback would apply to.
 *
 * Its package is not under `f2` on purpose: the Cucumber contexts of this module scan `f2`, and would pick it up.
 */
@Configuration(proxyBeanMethods = false)
@EnableAutoConfiguration
class SingleF2FunctionApplication {

    @Bean
    fun onlyFunction(): F2Function<String, String> = f2Function { value -> value.uppercase() }
}
