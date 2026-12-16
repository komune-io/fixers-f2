package f2.dsl.cqrs.error

import kotlin.js.JsExport
import kotlin.js.JsName

@JsExport
@JsName("F2Refusal")
data class F2Refusal(
    override val code: String,
    override val parameters: Map<String, String> = emptyMap(),
    override val citers: List<String> = emptyList(),
) : F2RefusalDTO
