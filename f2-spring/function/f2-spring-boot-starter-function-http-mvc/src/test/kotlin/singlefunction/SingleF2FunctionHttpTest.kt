package singlefunction

import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.springframework.boot.builder.SpringApplicationBuilder
import org.springframework.context.ConfigurableApplicationContext

/** An application with one F2 function answers 404 on a path no function has, as it does with several. */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class SingleF2FunctionHttpTest {

    private val client: HttpClient = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(TIMEOUT_SECONDS))
        .build()

    private lateinit var context: ConfigurableApplicationContext

    @BeforeAll
    fun start() {
        // Port 0: a port drawn at random can be taken.
        context = SpringApplicationBuilder(SingleF2FunctionApplication::class.java)
            .properties("server.port=0")
            .run()
    }

    @AfterAll
    fun stop() {
        context.close()
    }

    @Test
    fun `a path no function has answers 404`() {
        assertThat(post("/noSuchRoute").statusCode()).isEqualTo(NOT_FOUND)
    }

    @Test
    fun `the function still answers on its own path`() {
        val response = post("/onlyFunction")
        assertThat(response.statusCode()).isEqualTo(OK)
        assertThat(response.body()).contains("A")
    }

    private fun post(path: String): HttpResponse<String> {
        val port = context.environment.getRequiredProperty("local.server.port")
        val request = HttpRequest.newBuilder()
            .uri(URI.create("http://localhost:$port$path"))
            .timeout(Duration.ofSeconds(TIMEOUT_SECONDS))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString("\"a\""))
            .build()
        return client.send(request, HttpResponse.BodyHandlers.ofString())
    }

    private companion object {
        const val TIMEOUT_SECONDS = 20L
        const val OK = 200
        const val NOT_FOUND = 404
    }
}
