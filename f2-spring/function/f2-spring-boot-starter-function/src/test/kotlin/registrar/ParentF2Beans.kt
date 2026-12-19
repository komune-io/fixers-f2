package registrar

import f2.dsl.fnc.F2Function
import f2.dsl.fnc.f2Function
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

/**
 * An F2 bean of a parent context.
 *
 * Its package is not under `f2` on purpose: the Cucumber contexts of this module scan `f2`, and would pick it up.
 */
@Configuration(proxyBeanMethods = false)
class ParentF2Beans {

    @Bean
    fun parentFunction(): F2Function<String, String> = f2Function { value -> value.lowercase() }
}
