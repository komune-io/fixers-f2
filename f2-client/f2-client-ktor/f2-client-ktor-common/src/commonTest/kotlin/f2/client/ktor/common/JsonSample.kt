package f2.client.ktor.common

import kotlinx.serialization.Serializable

@Serializable
internal data class JsonSample(
    val name: String,
    val optional: String = "default",
    val nullable: String? = null,
)
