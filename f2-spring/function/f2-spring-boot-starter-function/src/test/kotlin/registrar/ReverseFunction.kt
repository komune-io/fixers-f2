package registrar

import f2.dsl.fnc.F2Function
import f2.dsl.fnc.f2Function

private val reverse: F2Function<String, String> = f2Function { value -> value.reversed() }

/** An F2 function declared by its class, as c2's `*FunctionImpl`: reverses each string. */
class ReverseFunction : F2Function<String, String> by reverse
