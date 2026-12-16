package f2.bdd.spring.lambda.vehicle

import kotlinx.serialization.Serializable

@Serializable
data class Vehicle(
    val name: String,
    val isBroken: Boolean
)
