package f2.client.ktor.http.model

import io.ktor.utils.io.ByteReadChannel

/** A file sent in a multipart upload. Not a data class: two channels never compare equal. */
@Suppress("UseDataClass") // two channels never compare equal, so a generated equals would never hold
class F2FilePart(
    val name: String,
    val content: ByteReadChannel,
    val contentType: String? = null
) {
    /** Builds a part from its bytes. */
    constructor(name: String, bytes: ByteArray, contentType: String? = null) :
        this(name, ByteReadChannel(bytes), contentType)
}
