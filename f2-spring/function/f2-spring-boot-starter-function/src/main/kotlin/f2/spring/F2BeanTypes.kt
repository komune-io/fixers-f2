package f2.spring

import java.lang.reflect.GenericArrayType
import java.lang.reflect.ParameterizedType
import java.lang.reflect.Type
import java.lang.reflect.TypeVariable
import java.lang.reflect.WildcardType
import org.springframework.beans.factory.BeanFactory
import org.springframework.beans.factory.HierarchicalBeanFactory
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory
import org.springframework.cloud.function.context.catalog.FunctionTypeUtils
import org.springframework.cloud.function.context.config.FunctionContextUtils
import org.springframework.core.ResolvableType
import reactor.core.publisher.Flux

/**
 * The types [F2FunctionRegistrar] registers an F2 bean with, read from its bean definition without creating it.
 */
internal class F2BeanTypes(private val beanFactory: ConfigurableListableBeanFactory) {

    /**
     * The bean's declared type seen as [f2Type]: its @Bean method's return type, which Kotlin writes with a typealias
     * expanded, as Spring Cloud Function's Kotlin lambda detection reads it; else the bean's class. Read from the
     * factory that holds its definition, this one or an ancestor: from any other, finding its type would create it.
     */
    fun declaredType(name: String, f2Type: Class<*>): ResolvableType {
        val owner = definingFactory(name)
        return FunctionContextUtils.findType(name, owner)
            ?.let { ResolvableType.forType(it).`as`(f2Type) }
            ?.takeUnless { it == ResolvableType.NONE }
            ?: ResolvableType.forClass(f2Type, owner.getType(name, false) ?: f2Type)
    }

    /**
     * `Flux` of the [index]th type argument of [declared]. A declared type argument is kept as it is written. A
     * sub-interface or an implementing class can leave type variables in it instead (`T`, `List<T>`), resolved
     * against the bean's declared type.
     */
    fun fluxOf(declared: ResolvableType, index: Int): Type {
        val argument = declared.getGeneric(index)
        val itemType = if (argument.type.hasTypeVariable()) {
            FunctionTypeUtils.resolveType(argument) ?: Any::class.java
        } else {
            argument.type
        }
        return ResolvableType.forClassWithGenerics(Flux::class.java, ResolvableType.forType(itemType)).type
    }

    private fun definingFactory(name: String): ConfigurableListableBeanFactory =
        generateSequence<BeanFactory>(beanFactory) { (it as? HierarchicalBeanFactory)?.parentBeanFactory }
            .filterIsInstance<ConfigurableListableBeanFactory>()
            .firstOrNull { it.containsBeanDefinition(name) }
            ?: beanFactory

    private fun Type.hasTypeVariable(): Boolean = when (this) {
        is TypeVariable<*> -> true
        is ParameterizedType -> actualTypeArguments.any { it.hasTypeVariable() }
        is WildcardType -> (upperBounds + lowerBounds).any { it.hasTypeVariable() }
        is GenericArrayType -> genericComponentType.hasTypeVariable()
        else -> false
    }
}
