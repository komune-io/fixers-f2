package f2.client.ktor.http

import f2.client.ktor.common.F2DefaultJson
import io.ktor.client.request.forms.ChannelProvider
import io.ktor.client.request.forms.FormPart
import io.ktor.client.request.forms.formData
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.util.reflect.TypeInfo
import io.ktor.utils.io.ByteReadChannel
import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.serializer

internal class FormDataBodyBuilder<T>(
    val json: Json = F2DefaultJson,
    queryTypeInfo: TypeInfo
) {
    private val formParts = mutableListOf<FormPart<*>>()

    @Suppress("UNCHECKED_CAST") // T is erased: the serializer is looked up from its TypeInfo
    private val querySerializer: KSerializer<T> =
        serializer(checkNotNull(queryTypeInfo.kotlinType) { "No Kotlin type to serialize the query" }) as KSerializer<T>

    fun toFormData() = formData { formParts.forEach { append(it) } }

    fun param(key: String, value: String, contentType: String? = null) {
        val headers = contentType
            ?.let { Headers.build { append(name = HttpHeaders.ContentType, value = contentType) } }
            ?: Headers.Empty

        formParts.add(
            FormPart(
                key = key,
                value = value,
                headers = headers
            )
        )
    }

    fun param(key: String, value: T) {
        param(key = key, value = value.toJson(), contentType = "application/json")
    }

    fun file(key: String, content: ByteReadChannel, filename: String, contentType: String?) {
        formParts.add(
            FormPart(
                key = key,
                value = ChannelProvider { content },
                headers = Headers.build {
                    append(name = HttpHeaders.ContentDisposition, value = "filename=$filename")
                    contentType?.let { append(name = HttpHeaders.ContentType, value = it) }
                }
            )
        )
    }

    private fun T.toJson(): String = json.encodeToString(querySerializer, this)
}
