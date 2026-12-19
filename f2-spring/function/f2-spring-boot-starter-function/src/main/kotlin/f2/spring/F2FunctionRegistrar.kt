package f2.spring

import f2.dsl.fnc.F2Consumer
import f2.dsl.fnc.F2Function
import f2.dsl.fnc.F2Supplier
import f2.dsl.fnc.F2SupplierSingle
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.BeanFactoryUtils
import org.springframework.beans.factory.SmartInitializingSingleton
import org.springframework.beans.factory.config.BeanPostProcessor
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory
import org.springframework.boot.context.properties.bind.Binder
import org.springframework.cloud.function.context.FunctionProperties
import org.springframework.cloud.function.context.FunctionRegistration
import org.springframework.cloud.function.context.FunctionRegistry
import org.springframework.cloud.function.context.catalog.FunctionTypeUtils
import org.springframework.core.Ordered
import org.springframework.core.PriorityOrdered
import org.springframework.core.ResolvableType
import org.springframework.core.env.Environment

/**
 * Registers every F2 bean with Spring Cloud Function's [FunctionRegistry], through its public
 * [FunctionRegistry.register]: an [F2Function], [F2Supplier], [F2SupplierSingle] or [F2Consumer], declared through a
 * typealias, a sub-interface or an implementing class, in this context or an ancestor.
 *
 * Spring Cloud Function's Kotlin lambda detection does not see an F2 bean: the F2 interfaces are plain fun interfaces,
 * not suspend function types. Each registration carries the Java type that detection derived when they were, its type
 * arguments read from the bean's declared type: `Function<Flux<T>, Flux<R>>`, `Supplier<Flux<R>>` for both suppliers,
 * `Consumer<Flux<T>>`.
 *
 * It registers when the registry is initialised, before anything can look a function up. A bean whose type cannot be
 * resolved is skipped with a warning naming it, so that one bean does not fail the application's startup.
 *
 * It finds an F2 bean by the type its definition declares, without creating any bean. A bean whose F2 type only its
 * instance shows is not registered: a raw `FactoryBean`, or a bean registered from a supplier with no target type.
 * Once the singletons are created, it warns about every such singleton it finds. Declare the F2 type on the
 * definition (an `@Bean` method's return type, a `FactoryBean<F2Function<T, R>>`, a target type) to register it.
 *
 * Once it has registered an F2 bean, it turns Spring Cloud Function's single function fallback off, unless
 * [SINGLE_FUNCTION_FALLBACK_PROPERTY] is set. With one function in the registry, that fallback answers a lookup by any
 * name with that function: every unknown HTTP path would reach it instead of answering 404. F2 beans were not in the
 * registry before it registered them, so the fallback never applied to them.
 */
class F2FunctionRegistrar(
    private val beanFactory: ConfigurableListableBeanFactory,
) : BeanPostProcessor, PriorityOrdered, SmartInitializingSingleton {

    private val logger = LoggerFactory.getLogger(F2FunctionRegistrar::class.java)

    private val types = F2BeanTypes(beanFactory)

    // Every F2 bean name it has handled: registered, refused or skipped.
    private val handled = mutableSetOf<String>()

    override fun postProcessAfterInitialization(bean: Any, beanName: String): Any {
        if (bean is FunctionRegistry) registerF2Beans(bean)
        return bean
    }

    /**
     * Its order among the [PriorityOrdered] post-processors, which Spring registers before creating any other bean.
     * Being one of them is what matters: the registry is created after it, even when an ordinary post-processor
     * depends on the registry. Last among them, it sees the registry once they have completed it.
     */
    override fun getOrder(): Int = Ordered.LOWEST_PRECEDENCE

    override fun afterSingletonsInstantiated() {
        if (singletonNamesFor(FunctionRegistry::class.java).isEmpty()) return
        // The singletons exist now: their instances show the F2 types their definitions did not declare.
        val unregistered = F2_TYPES.flatMap(::singletonNamesFor).distinct().filterNot { it in handled }
        if (unregistered.isNotEmpty()) {
            logger.warn(
                "F2 beans {} are not registered with Spring Cloud Function: their definitions do not declare their " +
                    "F2 type. Declare it (an @Bean method's return type, a typed FactoryBean, a target type).",
                unregistered,
            )
        }
    }

    // allowEagerInit = false: a lazy bean is not created for this.
    private fun singletonNamesFor(type: Class<*>): List<String> =
        BeanFactoryUtils.beanNamesForTypeIncludingAncestors(beanFactory, type, false, false).asList()

    private fun registerF2Beans(registry: FunctionRegistry) {
        val registrations = f2Registrations()
        registrations.forEach { registry.register(it) }
        val ineligible = beanFactory.getBeanProvider(FunctionProperties::class.java).getIfAvailable()
            ?.ineligibleDefinitions.orEmpty()
        if (registrations.any { it.isEligible(ineligible) }) disableSingleFunctionFallbackUnlessSet()
    }

    private fun f2Registrations(): List<FunctionRegistration<*>> = listOf(
        registrations(F2Function::class.java) { name, declared ->
            FunctionRegistration(F2FunctionAdapter(lazyBean(name)), name)
                .type(FunctionTypeUtils.functionType(types.fluxOf(declared, 0), types.fluxOf(declared, 1)))
        },
        registrations(F2Supplier::class.java) { name, declared ->
            FunctionRegistration(F2SupplierAdapter(lazyBean(name)), name)
                .type(FunctionTypeUtils.supplierType(types.fluxOf(declared, 0)))
        },
        registrations(F2SupplierSingle::class.java) { name, declared ->
            FunctionRegistration(F2SupplierSingleAdapter(lazyBean(name)), name)
                .type(FunctionTypeUtils.supplierType(types.fluxOf(declared, 0)))
        },
        registrations(F2Consumer::class.java) { name, declared ->
            FunctionRegistration(F2ConsumerAdapter(lazyBean(name)), name)
                .type(FunctionTypeUtils.consumerType(types.fluxOf(declared, 0)))
        },
    ).flatten()

    // includeNonSingletons = true, allowEagerInit = false: the bean definitions' declared types decide, no bean is
    // created this early.
    private fun registrations(
        f2Type: Class<*>,
        registration: (name: String, declared: ResolvableType) -> FunctionRegistration<*>,
    ): List<FunctionRegistration<*>> =
        BeanFactoryUtils.beanNamesForTypeIncludingAncestors(beanFactory, f2Type, true, false).mapNotNull { name ->
            handled += name
            resolveOrSkip(name) { registration(name, types.declaredType(name, f2Type)) }
        }

    // The type resolution of one bean fails on that bean alone (a missing class, a factory method it cannot find):
    // skipped, the others are registered and the application starts.
    private fun resolveOrSkip(name: String, resolve: () -> FunctionRegistration<*>): FunctionRegistration<*>? =
        runCatching(resolve).getOrElse { cause ->
            if (cause is VirtualMachineError) throw cause
            logger.warn(
                "F2 bean '{}' is not registered with Spring Cloud Function: its type cannot be resolved",
                name,
                cause,
            )
            null
        }

    // Unless the application set the property, in any form Spring Boot's relaxed binding accepts, to either value.
    // The registry reads the flag on every lookup, from the FunctionProperties bean it was built with.
    private fun disableSingleFunctionFallbackUnlessSet() {
        val isSet = Binder.get(beanFactory.getBean(Environment::class.java))
            .bind(SINGLE_FUNCTION_FALLBACK_PROPERTY, Boolean::class.javaObjectType)
            .isBound
        if (isSet) return
        beanFactory.getBeanProvider(FunctionProperties::class.java).ifAvailable { properties ->
            properties.isSingleFunctionFallbackEnabled = false
        }
    }

    // Resolved on the first call: the registry is initialised before the beans it registers may be.
    // The bean was matched by its F2 type; its type arguments, erased, cannot be checked.
    @Suppress("UNCHECKED_CAST")
    private fun <T> lazyBean(name: String): Lazy<T> = lazy { beanFactory.getBean(name) as T }

    /** Holds the property the registrar leaves to the application when it is set. */
    companion object {
        /** Spring Cloud Function's switch for its single function fallback. */
        const val SINGLE_FUNCTION_FALLBACK_PROPERTY = "spring.cloud.function.single-function-fallback-enabled"

        private val F2_TYPES = listOf(
            F2Function::class.java,
            F2Supplier::class.java,
            F2SupplierSingle::class.java,
            F2Consumer::class.java,
        )
    }
}

// Spring Cloud Function's registry silently drops a registration its ineligible definitions name, by one of its names
// or by its target's class name: the same rule, on the definitions read from its FunctionProperties.
private fun FunctionRegistration<*>.isEligible(ineligible: List<String>): Boolean {
    val targetClass = target.javaClass.name
    return ineligible.none { it in names || it in targetClass }
}
