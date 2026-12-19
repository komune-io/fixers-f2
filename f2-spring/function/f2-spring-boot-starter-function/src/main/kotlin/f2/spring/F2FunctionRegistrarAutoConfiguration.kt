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
         * Creates the [F2FunctionRegistrar]. Static, as a post-processor's @Bean method should be: Spring creates
         * post-processors before other beans, and an instance method would have it create this configuration that
         * early too, leaving it out of post-processing. Its argument, the bean factory, is resolved by the bean
         * factory as it calls the factory method, not by the autowiring post-processor, not registered yet.
         */
        @Bean
        @JvmStatic
        fun f2FunctionRegistrar(beanFactory: ConfigurableListableBeanFactory): F2FunctionRegistrar =
            F2FunctionRegistrar(beanFactory)
    }
}
