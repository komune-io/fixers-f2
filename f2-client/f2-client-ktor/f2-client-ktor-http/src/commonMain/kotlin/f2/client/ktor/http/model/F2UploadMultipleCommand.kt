package f2.client.ktor.http.model

/** One command and its files. */
data class F2UploadMultipleCommand<COMMAND>(
    override val command: COMMAND,
    val files: List<F2FilePart>
): F2UploadCommand<COMMAND> {
    override val fileMap: Map<F2FileKey, List<F2FilePart>> = mapOf("file" to files)
}
