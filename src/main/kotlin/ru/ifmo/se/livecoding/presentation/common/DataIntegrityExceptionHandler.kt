package ru.ifmo.se.livecoding.presentation.common

import org.springframework.core.Ordered
import org.springframework.core.annotation.Order
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import java.net.URI

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
class DataIntegrityExceptionHandler {
    @ExceptionHandler(DataIntegrityViolationException::class)
    fun handleDataIntegrityViolation(ex: DataIntegrityViolationException): ResponseEntity<ProblemDetail> {
        val causeMsg = ex.mostSpecificCause.message.orEmpty()
        val detail =
            if ("собеседовани" in causeMsg.lowercase()) {
                causeMsg.substringAfter("ERROR: ").trim().substringBefore("\n")
            } else {
                DEFAULT_CONFLICT_DETAIL
            }

        val problem =
            ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, detail).apply {
                type = URI.create("about:blank")
                title = "Conflict"
            }
        return ResponseEntity.status(HttpStatus.CONFLICT).body(problem)
    }

    private companion object {
        private const val DEFAULT_CONFLICT_DETAIL =
            "A resource with these unique attributes already exists or is referenced."
    }
}
