package f2.spring

import org.springframework.boot.autoconfigure.AutoConfiguration
import org.springframework.context.annotation.Import

/**
 * Registers the F2 beans with Spring Cloud Function: see [F2FunctionRegistrar].
 */
@AutoConfiguration
@Import(F2FunctionRegistrar::class)
class F2FunctionRegistrarAutoConfiguration
