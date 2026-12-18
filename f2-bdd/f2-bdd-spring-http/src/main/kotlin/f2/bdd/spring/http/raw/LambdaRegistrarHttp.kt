package f2.bdd.spring.http.raw

import f2.dsl.fnc.F2Consumer
import f2.dsl.fnc.F2Function
import f2.dsl.fnc.F2SupplierSingle
import f2.dsl.fnc.f2Consumer
import f2.dsl.fnc.f2Function
import f2.dsl.fnc.f2SupplierSingle
import kotlinx.coroutines.flow.map
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

/** A typealias over an F2 type, as the contracts of connect-im declare their functions. */
typealias RawRenameFunction = F2Function<RawPayload, RawPayload>

/** F2 beans of the shapes F2's registrar registers that the other features do not declare. */
@Configuration
class LambdaRegistrarHttp {

    /** A function bean typed by a typealias. */
    @Bean
    fun registrarAliasFunction(): RawRenameFunction = f2Function { payload -> payload.copy(name = "renamed") }

    /** A function bean typed by a sub-interface of [F2Function]. */
    @Bean
    fun registrarDecideFunction(): RawDecide<RawPayload, RawPayload> = RawDecide { payloads ->
        payloads.map { payload -> payload.copy(count = payload.count + 1) }
    }

    /** A single-value supplier bean. */
    @Bean
    fun registrarSupplierSingle(): F2SupplierSingle<RawPayload> = f2SupplierSingle { RawPayload("single", 1) }

    /** A consumer bean that accepts and drops: the scenario checks the status it answers with. */
    @Bean
    fun registrarConsumer(): F2Consumer<RawPayload> = f2Consumer { }
}
