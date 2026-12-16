package f2.client.ktor.http

import kotlinx.serialization.Serializable

@Serializable
data class UploadTestBody(val someData: String)
