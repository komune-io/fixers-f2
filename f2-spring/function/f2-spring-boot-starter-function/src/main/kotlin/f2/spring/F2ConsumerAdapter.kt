package f2.spring

import f2.dsl.fnc.F2Consumer
import java.util.function.Consumer
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactor.mono
import reactor.core.publisher.Flux

/**
 * An [F2Consumer] bean as Spring Cloud Function calls it: `Consumer<Flux<T>>`, the consumer invoked in a coroutine
 * on [dispatcher]: Unconfined, as Spring Cloud Function's Kotlin path.
 */
internal class F2ConsumerAdapter(
    bean: Lazy<F2Consumer<Any>>,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Unconfined,
) : Consumer<Flux<Any>> {

    private val consumer by bean

    // Fire and forget, as Spring Cloud Function's Kotlin path: accept returns once the consumer is started.
    override fun accept(input: Flux<Any>) {
        mono(dispatcher) { consumer(input.asFlow()) }.subscribe()
    }
}
