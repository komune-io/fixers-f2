package consumer

import f2.dsl.cqrs.error.F2Error
import f2.dsl.cqrs.error.F2Refusal
import f2.dsl.cqrs.exception.F2Exception
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.bind.annotation.RestControllerAdvice

/** An application that neither scans `f2` nor imports anything from it. */
@SpringBootApplication
class ConsumerApp {
    @RestController
    class WrappingController {
        /** What Spring Cloud Function does to a function's failure: wrap it once. */
        @GetMapping("/wrapped")
        fun wrapped(): String = throw IllegalStateException(
            "wrapper",
            F2Exception(error = F2Error(message = "Cited: it stays", code = 409, refusal = F2Refusal("item.CITED"))),
        )

        @GetMapping("/own")
        fun own(): String = throw IllegalArgumentException("the application's own")
    }

    /** The application's own handler for a type F2's wrappers share. */
    @RestControllerAdvice
    class OwnAdvice {
        @ExceptionHandler(IllegalArgumentException::class)
        fun own(ex: IllegalArgumentException): ResponseEntity<String> =
            ResponseEntity.status(HttpStatus.GONE).body("own: ${ex.message.orEmpty()}")
    }
}
