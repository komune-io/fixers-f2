package f2.spring

import f2.dsl.fnc.F2Function
import java.util.function.Function
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactor.asFlux
import kotlinx.coroutines.reactor.mono
import reactor.core.publisher.Flux

/**
 * An [F2Function] bean as Spring Cloud Function calls it: `Function<Flux<T>, Flux<R>>`, the function invoked
 * in an Unconfined coroutine, as Spring Cloud Function's Kotlin path.
 */
internal class F2FunctionAdapter(bean: Lazy<F2Function<Any, Any>>) : Function<Flux<Any>, Flux<Any>> {

    private val function by bean

    override fun apply(input: Flux<Any>): Flux<Any> =
        mono(Dispatchers.Unconfined) { function(input.asFlow()) }.flatMapMany { it.asFlux() }
}
