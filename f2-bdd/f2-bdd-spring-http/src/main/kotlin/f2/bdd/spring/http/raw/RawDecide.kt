package f2.bdd.spring.http.raw

import f2.dsl.fnc.F2Function

/** A sub-interface of [F2Function], as s2's `Decide`: a bean declared with it is an F2 function. */
fun interface RawDecide<C, E> : F2Function<C, E>
