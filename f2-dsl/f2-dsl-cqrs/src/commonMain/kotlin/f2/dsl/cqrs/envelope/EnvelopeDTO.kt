package f2.dsl.cqrs.envelope

import f2.dsl.cqrs.Message
import kotlin.js.JsExport
import kotlin.js.JsName

@JsExport
@JsName("EnvelopeDTO")
interface EnvelopeDTO<T>: WithEnvelopeId, WithEnvelopeData<T>, Message {
    override val id: String
    override val data: T
    val type: String
    val datacontenttype: String?
    val specversion: String?
    val source: String?
    val time: String?
}
