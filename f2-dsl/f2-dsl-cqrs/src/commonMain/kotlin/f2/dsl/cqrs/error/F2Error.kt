package f2.dsl.cqrs.error

import kotlin.js.JsExport
import kotlin.js.JsName
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

// Not @Serializable: the wire body is flat (`refusal` is the code beside `message`, `parameters`, `citers`), and
// both ends write and read it by hand — a serializer would write another shape.
@JsExport
@JsName("F2Error")
@OptIn(ExperimentalTime::class)
open class F2Error(
    override val message: String,
    override val id: String? = null,
    override val timestamp: String = Clock.System.now().toString(),
    override val code: Int = HttpRefusal.UNEXPECTED.status,
    override val requestId: String? = null,
    override val refusal: F2Refusal? = null,
) : F2ErrorDTO {
    override fun toString(): String {
        return "F2Error(timestamp='$timestamp', code=$code, requestId='${requestId ?: "null"}', " +
            "refusal=${refusal?.code ?: "null"}, message='$message')"
    }
}
