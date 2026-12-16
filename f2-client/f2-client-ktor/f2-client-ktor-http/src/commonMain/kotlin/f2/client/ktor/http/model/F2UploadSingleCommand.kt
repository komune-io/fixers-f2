package f2.client.ktor.http.model

/** One command and its file. */
data class F2UploadSingleCommand<COMMAND>(
    override val command: COMMAND,
    val file: F2FilePart
): F2UploadCommand<COMMAND> {
    override val fileMap: Map<F2FileKey, List<F2FilePart>> = mapOf("file" to listOf(file))
}
