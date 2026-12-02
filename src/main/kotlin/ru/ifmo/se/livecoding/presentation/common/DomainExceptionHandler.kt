package ru.ifmo.se.livecoding.presentation.common

import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import ru.ifmo.se.livecoding.domain.common.DomainBadRequestException
import ru.ifmo.se.livecoding.domain.common.DomainConflictException
import ru.ifmo.se.livecoding.domain.common.DomainForbiddenException
import ru.ifmo.se.livecoding.domain.common.DomainNotFoundException
import ru.ifmo.se.livecoding.domain.common.DomainUnauthorizedException
import java.net.URI

@RestControllerAdvice
class DomainExceptionHandler {
    @ExceptionHandler(DomainNotFoundException::class)
    fun handleNotFound(ex: DomainNotFoundException): ResponseEntity<ProblemDetail> =
        createProblemResponse(HttpStatus.NOT_FOUND, "Not Found", ex.message ?: "Resource not found.")

    @ExceptionHandler(DomainBadRequestException::class)
    fun handleBadRequest(ex: DomainBadRequestException): ResponseEntity<ProblemDetail> =
        createProblemResponse(HttpStatus.BAD_REQUEST, "Bad Request", ex.message ?: "Bad request.")

    @ExceptionHandler(DomainConflictException::class)
    fun handleConflict(ex: DomainConflictException): ResponseEntity<ProblemDetail> =
        createProblemResponse(HttpStatus.CONFLICT, "Conflict", ex.message ?: "Conflict.")

    @ExceptionHandler(DomainForbiddenException::class)
    fun handleForbidden(ex: DomainForbiddenException): ResponseEntity<ProblemDetail> =
        createProblemResponse(HttpStatus.FORBIDDEN, "Forbidden", ex.message ?: "Access is denied.")

    @ExceptionHandler(DomainUnauthorizedException::class)
    fun handleUnauthorized(ex: DomainUnauthorizedException): ResponseEntity<ProblemDetail> =
        createProblemResponse(HttpStatus.UNAUTHORIZED, "Unauthorized", ex.message ?: "Unauthorized.")

    private fun createProblemResponse(
        status: HttpStatus,
        title: String,
        detail: String,
    ): ResponseEntity<ProblemDetail> {
        val problem =
            ProblemDetail.forStatusAndDetail(status, detail).apply {
                type = URI.create("about:blank")
                this.title = title
            }
        return ResponseEntity.status(status).body(problem)
    }
}
