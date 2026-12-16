package f2.client.ktor.http

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UploadTestEvent(@SerialName("ok") val isOk: Boolean)
