package ownattributes

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.boot.webflux.autoconfigure.error.DefaultErrorWebExceptionHandler
import org.springframework.boot.webflux.error.ErrorWebExceptionHandler
import org.springframework.context.ApplicationContext
import org.springframework.test.web.reactive.server.WebTestClient

@SpringBootTest(classes = [OwnAttributesApp::class], webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class F2ExceptionWebFluxOwnAttributesTest(
    @LocalServerPort private val port: Int,
    @Autowired private val context: ApplicationContext,
) {

    @Test
    fun `Spring Boot's handler answers with the application's own error attributes, at the status they name`() {
        WebTestClient.bindToServer().baseUrl("http://localhost:$port").build()
            .get()
            .uri("/missing")
            .exchange()
            .expectStatus()
            .isNotFound
            .expectBody()
            .jsonPath("$.own")
            .isEqualTo("yes")
        assertThat(context.getBeansOfType(ErrorWebExceptionHandler::class.java).values)
            .hasExactlyElementsOfTypes(DefaultErrorWebExceptionHandler::class.java)
    }
}
