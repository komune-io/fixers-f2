package f2.client.ktor.http

/**
 * The JSON of a [T]: what a function sends and answers on the wire. Declared by the `Json<T>` type at the head
 * of every TypeScript contract, never by Kotlin, which only names it.
 */
@JsName("Json")
external interface JsonOf<T>
