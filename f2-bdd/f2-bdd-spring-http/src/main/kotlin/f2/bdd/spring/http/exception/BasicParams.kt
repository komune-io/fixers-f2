package f2.bdd.spring.http.exception

import kotlinx.serialization.Serializable

@Serializable
data class BasicParams(
    val name: String,
    val description: String
)
