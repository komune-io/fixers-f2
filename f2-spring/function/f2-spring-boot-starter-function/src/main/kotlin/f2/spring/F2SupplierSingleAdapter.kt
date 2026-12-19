package f2.spring

import f2.dsl.fnc.F2SupplierSingle
import java.util.function.Supplier
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.reactor.asFlux
import kotlinx.coroutines.reactor.mono
import reactor.core.publisher.Flux

/**
 * An [F2SupplierSingle] bean as Spring Cloud Function calls it: `Supplier<Flux<R>>` of its one value, the supplier
 * invoked in an Unconfined coroutine, as Spring Cloud Function's Kotlin path.
 */
internal class F2SupplierSingleAdapter(bean: Lazy<F2SupplierSingle<Any>>) : Supplier<Flux<Any>> {

    private val supplier by bean

    override fun get(): Flux<Any> =
        mono(Dispatchers.Unconfined) { flowOf(supplier()) }.flatMapMany { it.asFlux() }
}
