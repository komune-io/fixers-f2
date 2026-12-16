package consumer

import f2.spring.exception.NotFoundException
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.context.annotation.Bean
import org.springframework.web.reactive.function.server.RouterFunction
import org.springframework.web.reactive.function.server.ServerResponse
import org.springframework.web.reactive.function.server.router

/** An application that neither scans `f2` nor imports anything from it: the error body is F2's all the same. */
@SpringBootApplication
class ConsumerApp {
    @Bean
    fun consumerRoutes(): RouterFunction<ServerResponse> = router {
        GET("/missing") { throw NotFoundException(name = "Item", id = "jdbc:postgresql://db-internal:5432/app") }
    }
}
