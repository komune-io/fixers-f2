package ownattributes

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.web.error.ErrorAttributeOptions
import org.springframework.boot.webflux.error.DefaultErrorAttributes
import org.springframework.boot.webflux.error.ErrorAttributes
import org.springframework.http.HttpStatus
import org.springframework.web.server.ResponseStatusException
import org.springframework.context.annotation.Bean
import org.springframework.web.reactive.function.server.RouterFunction
import org.springframework.web.reactive.function.server.ServerRequest
import org.springframework.web.reactive.function.server.ServerResponse
import org.springframework.web.reactive.function.server.router

/** An application that declares its own error attributes. */
@SpringBootApplication
class OwnAttributesApp {
    @Bean
    fun ownErrorAttributes(): ErrorAttributes = object : DefaultErrorAttributes() {
        override fun getErrorAttributes(request: ServerRequest, options: ErrorAttributeOptions) =
            super.getErrorAttributes(request, options).apply { this["own"] = "yes" }
    }

    @Bean
    fun ownRoutes(): RouterFunction<ServerResponse> = router {
        GET("/missing") { throw ResponseStatusException(HttpStatus.NOT_FOUND) }
    }
}
