package beanshapes

import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration
import java.util.concurrent.TimeUnit
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.springframework.boot.builder.SpringApplicationBuilder
import org.springframework.context.ConfigurableApplicationContext

/**
 * Each F2 bean shape answers over HTTP and is invoked once per request, on Spring Cloud Function's own Kotlin
 * classes: F2 no longer ships copies of them.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class BeanShapesHttpTest {

    private val client: HttpClient = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(TIMEOUT_SECONDS))
        .build()

    private lateinit var context: ConfigurableApplicationContext

    private val beans: BeanShapesApplication
        get() = context.getBean(BeanShapesApplication::class.java)

    @BeforeAll
    fun start() {
        // Port 0: a port drawn at random can be taken.
        context = SpringApplicationBuilder(BeanShapesApplication::class.java)
            .properties("server.port=0")
            .run()
    }

    @AfterAll
    fun stop() {
        context.close()
    }

    @Test
    fun `a function answers once per request`() {
        val response = send(post("/shapeFunction"))

        assertThat(response.statusCode()).isEqualTo(OK)
        assertThat(response.body()).contains("SHAPE")
        assertThat(beans.functionCalls).hasValue(1)
    }

    @Test
    fun `a supplier answers once per request`() {
        val response = send(request("/shapeSupplier").GET().build())

        assertThat(response.statusCode()).isEqualTo(OK)
        assertThat(response.body()).contains("supplied")
        assertThat(beans.supplierCalls).hasValue(1)
    }

    @Test
    fun `a consumer accepts once per request`() {
        val response = send(post("/shapeConsumer"))

        assertThat(response.statusCode()).isEqualTo(ACCEPTED)
        val consumed = beans.consumed.get(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        assertThat(consumed).singleElement().asString().contains("shape")
        assertThat(beans.consumerCalls).hasValue(1)
    }

    private fun post(path: String): HttpRequest = request(path)
        .header("Content-Type", "application/json")
        .POST(HttpRequest.BodyPublishers.ofString("\"shape\""))
        .build()

    private fun request(path: String): HttpRequest.Builder {
        val port = context.environment.getRequiredProperty("local.server.port")
        return HttpRequest.newBuilder()
            .uri(URI.create("http://localhost:$port$path"))
            .timeout(Duration.ofSeconds(TIMEOUT_SECONDS))
    }

    private fun send(request: HttpRequest): HttpResponse<String> =
        client.send(request, HttpResponse.BodyHandlers.ofString())

    private companion object {
        const val TIMEOUT_SECONDS = 20L
        const val OK = 200
        const val ACCEPTED = 202
    }
}
