package f2.spring

import f2.dsl.fnc.F2Consumer
import f2.dsl.fnc.F2Function
import f2.dsl.fnc.F2Supplier
import f2.dsl.fnc.F2SupplierSingle
import java.lang.reflect.GenericArrayType
import java.lang.reflect.ParameterizedType
import java.lang.reflect.Type
import java.lang.reflect.TypeVariable
import java.lang.reflect.WildcardType
import org.springframework.beans.factory.config.BeanPostProcessor
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory
import org.springframework.boot.context.properties.bind.Binder
import org.springframework.cloud.function.context.FunctionProperties
import org.springframework.cloud.function.context.FunctionRegistration
import org.springframework.cloud.function.context.FunctionRegistry
import org.springframework.cloud.function.context.catalog.FunctionTypeUtils
import org.springframework.cloud.function.context.config.FunctionContextUtils
import org.springframework.core.Ordered
import org.springframework.core.PriorityOrdered
import org.springframework.core.ResolvableType
import org.springframework.core.env.Environment
import reactor.core.publisher.Flux

/**
 * Registers every F2 bean with Spring Cloud Function's [FunctionRegistry], through its public
 * [FunctionRegistry.register]: an [F2Function], [F2Supplier], [F2SupplierSingle] or [F2Consumer], declared through a
 * typealias, a sub-interface or an implementing class.
 *
 * Spring Cloud Function's Kotlin lambda detection does not see an F2 bean: the F2 interfaces are plain fun interfaces,
 * not suspend function types. Each registration carries the Java type that detection derived when they were, its type
 * arguments read from the bean's declared type: `Function<Flux<T>, Flux<R>>`, `Supplier<Flux<R>>` for both suppliers,
 * `Consumer<Flux<T>>`.
 *
 * It registers when the registry is initialised, before anything can look a function up. [PriorityOrdered] puts it
 * in place before the post-processors that could need the registry.
 *
 * Once it has registered an F2 bean, it turns Spring Cloud Function's single function fallback off, unless
 * [SINGLE_FUNCTION_FALLBACK_PROPERTY] is set. With one function in the registry, that fallback answers a lookup by any
 * name with that function: every unknown HTTP path would reach it instead of answering 404. F2 beans were not in the
 * registry before it registered them, so the fallback never applied to them.
 */
class F2FunctionRegistrar(
    private val beanFactory: ConfigurableListableBeanFactory,
) : BeanPostProcessor, PriorityOrdered {

    override fun postProcessAfterInitialization(bean: Any, beanName: String): Any {
        if (bean is FunctionRegistry) registerF2Beans(bean)
        return bean
    }

    override fun getOrder(): Int = Ordered.LOWEST_PRECEDENCE

    private fun registerF2Beans(registry: FunctionRegistry) {
        val registered = registerEachF2Bean(registry)
        if (registered > 0 && !isSingleFunctionFallbackSet()) disableSingleFunctionFallback()
    }

    // The number of F2 beans registered.
    private fun registerEachF2Bean(registry: FunctionRegistry): Int {
        val functions = register(registry, F2Function::class.java) { name, declared ->
            FunctionRegistration(F2FunctionAdapter(lazyBean(name)), name)
                .type(FunctionTypeUtils.functionType(fluxOf(declared, 0), fluxOf(declared, 1)))
        }
        val suppliers = register(registry, F2Supplier::class.java) { name, declared ->
            FunctionRegistration(F2SupplierAdapter(lazyBean(name)), name)
                .type(FunctionTypeUtils.supplierType(fluxOf(declared, 0)))
        }
        val singleSuppliers = register(registry, F2SupplierSingle::class.java) { name, declared ->
            FunctionRegistration(F2SupplierSingleAdapter(lazyBean(name)), name)
                .type(FunctionTypeUtils.supplierType(fluxOf(declared, 0)))
        }
        val consumers = register(registry, F2Consumer::class.java) { name, declared ->
            FunctionRegistration(F2ConsumerAdapter(lazyBean(name)), name)
                .type(FunctionTypeUtils.consumerType(fluxOf(declared, 0)))
        }
        return functions + suppliers + singleSuppliers + consumers
    }

    // allowEagerInit = false: the bean definitions' declared types decide, no bean is created this early.
    // Returns the number of beans registered.
    private fun <T : Any> register(
        registry: FunctionRegistry,
        f2Type: Class<*>,
        registration: (name: String, declared: ResolvableType) -> FunctionRegistration<T>,
    ): Int {
        val names = beanFactory.getBeanNamesForType(f2Type, true, false)
        for (name in names) {
            registry.register(registration(name, declaredType(name, f2Type)))
        }
        return names.size
    }

    // Set in any form Spring Boot's relaxed binding accepts, to either value.
    private fun isSingleFunctionFallbackSet(): Boolean =
        Binder.get(beanFactory.getBean(Environment::class.java))
            .bind(SINGLE_FUNCTION_FALLBACK_PROPERTY, Boolean::class.javaObjectType)
            .isBound

    // The registry reads the flag on every lookup, from the FunctionProperties bean it was built with.
    private fun disableSingleFunctionFallback() {
        beanFactory.getBeanProvider(FunctionProperties::class.java).ifAvailable { properties ->
            properties.isSingleFunctionFallbackEnabled = false
        }
    }

    // The bean's declared type seen as [f2Type]: its @Bean method's return type, which Kotlin writes with a typealias
    // expanded, as Spring Cloud Function's Kotlin lambda detection reads it; else the bean's class.
    private fun declaredType(name: String, f2Type: Class<*>): ResolvableType =
        FunctionContextUtils.findType(name, beanFactory)
            ?.let { ResolvableType.forType(it).`as`(f2Type) }
            ?.takeUnless { it == ResolvableType.NONE }
            ?: ResolvableType.forClass(f2Type, beanFactory.getType(name, false) ?: f2Type)

    // A declared type argument is kept as it is written. A sub-interface or an implementing class can leave type
    // variables in it instead (`T`, `List<T>`), resolved against the bean's declared type.
    private fun fluxOf(declared: ResolvableType, index: Int): Type {
        val argument = declared.getGeneric(index)
        val itemType = if (argument.type.hasTypeVariable()) {
            FunctionTypeUtils.resolveType(argument) ?: Any::class.java
        } else {
            argument.type
        }
        return ResolvableType.forClassWithGenerics(Flux::class.java, ResolvableType.forType(itemType)).type
    }

    private fun Type.hasTypeVariable(): Boolean = when (this) {
        is TypeVariable<*> -> true
        is ParameterizedType -> actualTypeArguments.any { it.hasTypeVariable() }
        is WildcardType -> (upperBounds + lowerBounds).any { it.hasTypeVariable() }
        is GenericArrayType -> genericComponentType.hasTypeVariable()
        else -> false
    }

    // Resolved on the first call: the registry is initialised before the beans it registers may be.
    // The bean was matched by its F2 type; its type arguments, erased, cannot be checked.
    @Suppress("UNCHECKED_CAST")
    private fun <T> lazyBean(name: String): Lazy<T> = lazy { beanFactory.getBean(name) as T }

    /** Holds the property the registrar leaves to the application when it is set. */
    companion object {
        /** Spring Cloud Function's switch for its single function fallback. */
        const val SINGLE_FUNCTION_FALLBACK_PROPERTY = "spring.cloud.function.single-function-fallback-enabled"
    }
}
