package registrar

import org.springframework.cloud.function.context.FunctionRegistration
import org.springframework.cloud.function.context.FunctionRegistry

/** A [FunctionRegistry] that only keeps what it is given, by name. */
class RecordingFunctionRegistry : FunctionRegistry {

    val registrations: MutableMap<String, FunctionRegistration<*>> = mutableMapOf()

    override fun <T> register(registration: FunctionRegistration<T>) {
        registration.names.forEach { name -> registrations[name] = registration }
    }

    override fun <T> lookup(
        type: Class<*>?,
        functionDefinition: String?,
        vararg expectedOutputMimeTypes: String?
    ): T? = null

    override fun getNames(type: Class<*>?): Set<String> = registrations.keys
}
