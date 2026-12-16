package f2.client.ktor.http

import kotlinx.serialization.Serializable

@Serializable
data class TestResponse(val result: String, val count: Int)
