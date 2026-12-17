package registrar

import f2.dsl.fnc.F2Function

/** A sub-interface of [F2Function] whose type variable sits inside its type arguments. */
fun interface RegistrarBatch<T> : F2Function<List<T>, List<T>>
