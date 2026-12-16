package f2.client

import f2.dsl.fnc.F2Consumer
import f2.dsl.fnc.F2Function
import f2.dsl.fnc.F2Supplier
import io.ktor.util.reflect.TypeInfo
import kotlinx.coroutines.flow.emptyFlow

internal class RecordingF2Client : F2Client {
    override val type: F2ClientType = F2ClientType.HTTP
    var route: String? = null
    var queryTypeInfo: TypeInfo? = null
    var responseTypeInfo: TypeInfo? = null

    override fun <RESPONSE> supplier(route: String, responseTypeInfo: TypeInfo): F2Supplier<RESPONSE> {
        this.route = route
        this.responseTypeInfo = responseTypeInfo
        return F2Supplier { emptyFlow() }
    }

    override fun <QUERY, RESPONSE> function(
        route: String, queryTypeInfo: TypeInfo, responseTypeInfo: TypeInfo
    ): F2Function<QUERY, RESPONSE> {
        this.route = route
        this.queryTypeInfo = queryTypeInfo
        this.responseTypeInfo = responseTypeInfo
        return F2Function { emptyFlow() }
    }

    override fun <QUERY> consumer(route: String, queryTypeInfo: TypeInfo): F2Consumer<QUERY> {
        this.route = route
        this.queryTypeInfo = queryTypeInfo
        return F2Consumer { }
    }
}
