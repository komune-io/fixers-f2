package f2.spring

import org.springframework.beans.factory.config.ConfigurableListableBeanFactory
import org.springframework.boot.autoconfigure.AutoConfiguration
import org.springframework.context.annotation.Bean

/**
 * Registers the F2 beans with Spring Cloud Function: see [F2FunctionRegistrar].
 */
@AutoConfiguration
class F2FunctionRegistrarAutoConfiguration private constructor() {

    /** Holds the registrar's static factory method. */
    companion object {
        /**
         * Creates the [F2FunctionRegistrar]. Static: Spring creates a post-processor before any configuration, and a
         * PriorityOrdered one before the post-processors that autowire constructors, so its factory method resolves
         * the bean factory itself.
         */
        @Bean
        @JvmStatic
        fun f2FunctionRegistrar(beanFactory: ConfigurableListableBeanFactory): F2FunctionRegistrar =
            F2FunctionRegistrar(beanFactory)
    }
}
