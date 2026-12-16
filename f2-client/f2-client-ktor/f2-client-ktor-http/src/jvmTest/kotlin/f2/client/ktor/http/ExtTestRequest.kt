package f2.client.ktor.http

import kotlinx.serialization.Serializable

@Serializable
data class ExtTestRequest(val id: String, val value: Int)
