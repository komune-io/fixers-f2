package ownattributes

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.web.error.ErrorAttributeOptions
import org.springframework.boot.webmvc.error.DefaultErrorAttributes
import org.springframework.boot.webmvc.error.ErrorAttributes
import org.springframework.context.annotation.Bean
import org.springframework.web.context.request.WebRequest

/** An application that declares its own error attributes. */
@SpringBootApplication
class OwnAttributesApp {
    @Bean
    fun ownErrorAttributes(): ErrorAttributes = object : DefaultErrorAttributes() {
        override fun getErrorAttributes(webRequest: WebRequest, options: ErrorAttributeOptions) =
            super.getErrorAttributes(webRequest, options).apply { this["own"] = "yes" }
    }
}
