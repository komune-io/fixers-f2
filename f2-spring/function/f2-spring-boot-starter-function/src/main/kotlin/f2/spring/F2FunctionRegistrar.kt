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
import org.springframework.cloud.function.context.FunctionRegistration
import org.springframework.cloud.function.context.FunctionRegistry
import org.springframework.cloud.function.context.catalog.FunctionTypeUtils
import org.springframework.cloud.function.context.config.FunctionContextUtils
import org.springframework.core.Ordered
import org.springframework.core.PriorityOrdered
import org.springframework.core.ResolvableType
import reactor.core.publisher.Flux

/**
 * Registers every F2 bean with Spring Cloud Function's [FunctionRegistry], through its public
 * [FunctionRegistry.register]: an [F2Function], [F2Supplier], [F2SupplierSingle] or [F2Consumer], declared through a
 * typealias, a sub-interface or an implementing class.
 *
 * The registry looks a registration up before it inspects the bean factory, so an F2 bean never reaches Spring Cloud
 * Function's Kotlin lambda detection, which only knows F2 because its interfaces extend a suspend function type. Each
 * registration carries the Java type that detection derives, its type arguments read from the bean's declared type:
 * `Function<Flux<T>, Flux<R>>`, `Supplier<Flux<R>>` for both suppliers, `Consumer<Flux<T>>`.
 *
 * It registers when the registry is initialised, before anything can look a function up. [PriorityOrdered] puts it
 * in place before the post-processors that could need the registry.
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
        register(registry, F2Function::class.java) { name, declared ->
            FunctionRegistration(F2FunctionAdapter(lazyBean(name)), name)
                .type(FunctionTypeUtils.functionType(fluxOf(declared, 0), fluxOf(declared, 1)))
        }
        register(registry, F2Supplier::class.java) { name, declared ->
            FunctionRegistration(F2SupplierAdapter(lazyBean(name)), name)
                .type(FunctionTypeUtils.supplierType(fluxOf(declared, 0)))
        }
        register(registry, F2SupplierSingle::class.java) { name, declared ->
            FunctionRegistration(F2SupplierSingleAdapter(lazyBean(name)), name)
                .type(FunctionTypeUtils.supplierType(fluxOf(declared, 0)))
        }
        register(registry, F2Consumer::class.java) { name, declared ->
            FunctionRegistration(F2ConsumerAdapter(lazyBean(name)), name)
                .type(FunctionTypeUtils.consumerType(fluxOf(declared, 0)))
        }
    }

    // allowEagerInit = false: the bean definitions' declared types decide, no bean is created this early.
    private fun <T : Any> register(
        registry: FunctionRegistry,
        f2Type: Class<*>,
        registration: (name: String, declared: ResolvableType) -> FunctionRegistration<T>,
    ) {
        for (name in beanFactory.getBeanNamesForType(f2Type, true, false)) {
            registry.register(registration(name, declaredType(name, f2Type)))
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
}
