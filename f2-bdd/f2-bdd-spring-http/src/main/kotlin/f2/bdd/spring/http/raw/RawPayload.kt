package f2.bdd.spring.http.raw

import kotlinx.serialization.Serializable

@Serializable
data class RawPayload(
    val name: String,
    val count: Int
)
