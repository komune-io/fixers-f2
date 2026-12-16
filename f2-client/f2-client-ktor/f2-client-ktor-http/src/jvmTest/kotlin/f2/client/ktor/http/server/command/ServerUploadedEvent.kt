package f2.client.ktor.http.server.command

import kotlinx.serialization.Serializable

@Serializable
data class ServerUploadedEvent(
    val base64: String
)
