package registrar

/** Holds a method that is not a bean factory method: a bean definition naming it has a type nothing can resolve. */
class MismatchedFactory {

    fun take(value: String): String = value
}
