package f2.client.ktor.http

import kotlinx.serialization.Serializable

@Serializable
data class TestRequest(val id: String, val value: Int)
