package f2.client.ktor.http.model

typealias F2FileKey = String

interface F2UploadCommand<COMMAND> {
    val command: COMMAND
    val fileMap: Map<F2FileKey, List<F2FilePart>>
}
