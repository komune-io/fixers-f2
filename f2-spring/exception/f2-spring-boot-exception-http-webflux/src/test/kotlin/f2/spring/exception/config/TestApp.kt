package f2.spring.exception.config

import f2.dsl.cqrs.error.F2Error
import f2.dsl.cqrs.error.F2Refusal
import f2.dsl.cqrs.exception.F2Exception
import f2.spring.exception.ConflictException
import f2.spring.exception.F2HttpException
import f2.spring.exception.ForbiddenAccessException
import f2.spring.exception.NotFoundException
import f2.spring.exception.statusError
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.context.annotation.Bean
import org.springframework.http.HttpStatus
import org.springframework.web.reactive.function.server.RouterFunction
import org.springframework.web.reactive.function.server.ServerResponse
import org.springframework.web.reactive.function.server.router
import org.springframework.web.server.ResponseStatusException
import org.springframework.web.server.WebFilter
import tools.jackson.databind.json.JsonMapper

@SpringBootApplication
class TestApp {

    @Bean
    fun refusingFilter(jsonMapper: JsonMapper) = WebFilter { exchange, chain ->
        if (exchange.request.path.value() == "/filtered") {
            exchange.writeRefusal(statusError(HttpStatus.UNAUTHORIZED), jsonMapper)
        } else {
            chain.filter(exchange)
        }
    }

    @Bean
    fun routes(): RouterFunction<ServerResponse> = router {
        GET("/not-found") {
            throw NotFoundException(name = "User", id = "123")
        }
        GET("/forbidden") {
            throw ForbiddenAccessException("Access denied to this resource")
        }
        GET("/conflict") {
            throw ConflictException(entity = "User", property = "email", value = "test@example.com")
        }
        GET("/f2-exception") {
            throw F2Exception(F2Error(message = "Something broke", code = 500))
        }
        GET("/refusal") {
            throw F2HttpException(
                status = HttpStatus.CONFLICT, message = "The item is cited: it stays",
                refusal = F2Refusal("item.CITED", parameters = mapOf("id" to "i-1"), citers = listOf("A")),
            )
        }
        GET("/wrapped-refusal") {
            throw IllegalStateException(
                "outer",
                IllegalStateException("inner", NotFoundException(name = "User", id = "9")),
            )
        }
        GET("/generic-error") {
            throw IllegalStateException("unexpected")
        }
        GET("/raw-status-exception") {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "raw bad request")
        }
        GET("/raw-status-exception-404") {
            throw ResponseStatusException(HttpStatus.NOT_FOUND, "raw not found")
        }
        POST("/kotlin-null-field") { request ->
            request.bodyToMono(RequiredNameBody::class.java).flatMap { ServerResponse.ok().build() }
        }
    }
}
