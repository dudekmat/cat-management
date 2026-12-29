package com.github.dudekmat.catmanagement.common.error

import org.slf4j.LoggerFactory
import org.springframework.beans.TypeMismatchException
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.HttpStatusCode
import org.springframework.http.ProblemDetail
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.security.access.AccessDeniedException
import org.springframework.security.core.AuthenticationException
import org.springframework.security.web.csrf.CsrfException
import org.springframework.web.bind.MissingServletRequestParameterException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.context.request.WebRequest
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler
import tools.jackson.core.JacksonException

@RestControllerAdvice
class GlobalExceptionHandler : ResponseEntityExceptionHandler() {

    private val log = LoggerFactory.getLogger(javaClass)

    @ExceptionHandler
    fun handle(ex: InvalidInputException) = problem(HttpStatus.BAD_REQUEST, "Validation failed", ex.errors)

    @ExceptionHandler
    fun handle(ex: BusinessRuleException) =
        problem(HttpStatus.UNPROCESSABLE_CONTENT, ex.message, listOf(FieldError(ex.field, ex.message.orEmpty())))

    @ExceptionHandler
    fun handle(ex: ConflictException) =
        problem(HttpStatus.CONFLICT, ex.message, listOf(FieldError(ex.field, ex.message.orEmpty())))

    @ExceptionHandler
    fun handle(ex: NotFoundException) = problem(HttpStatus.NOT_FOUND, ex.message)

    @ExceptionHandler
    fun handle(ex: AccountChangedException) = problem(HttpStatus.PRECONDITION_FAILED, ex.message)

    @ExceptionHandler
    fun handle(ex: InvalidCredentialsException) = problem(HttpStatus.UNAUTHORIZED, ex.message)

    @ExceptionHandler
    fun handle(ex: AuthenticationException): ProblemDetail {
        log.debug("Unauthenticated request", ex)
        return problem(HttpStatus.UNAUTHORIZED, "Sign in to continue")
    }

    @ExceptionHandler
    fun handle(ex: AccessDeniedException) = when (ex) {
        is CsrfException -> problem(HttpStatus.FORBIDDEN, "Missing or invalid CSRF token")
        else -> problem(HttpStatus.FORBIDDEN, "You do not have permission to do this")
    }

    @ExceptionHandler
    fun handle(ex: Exception): ProblemDetail {
        log.error("Unexpected error", ex)
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong")
    }

    override fun handleHttpMessageNotReadable(
        ex: HttpMessageNotReadableException,
        headers: HttpHeaders,
        status: HttpStatusCode,
        request: WebRequest,
    ): ResponseEntity<Any>? {
        val field = (ex.cause as? JacksonException)?.path?.mapNotNull { it.propertyName }?.joinToString(".")
        val errors = if (field.isNullOrEmpty()) emptyList() else listOf(FieldError(field, "is missing or invalid"))
        val body = problem(HttpStatus.BAD_REQUEST, "Malformed request body", errors)
        return handleExceptionInternal(ex, body, headers, status, request)
    }

    override fun handleTypeMismatch(
        ex: TypeMismatchException,
        headers: HttpHeaders,
        status: HttpStatusCode,
        request: WebRequest,
    ): ResponseEntity<Any>? = invalidParameter(ex, ex.propertyName, "is invalid", headers, status, request)

    override fun handleMissingServletRequestParameter(
        ex: MissingServletRequestParameterException,
        headers: HttpHeaders,
        status: HttpStatusCode,
        request: WebRequest,
    ): ResponseEntity<Any>? = invalidParameter(ex, ex.parameterName, "is required", headers, status, request)

    private fun invalidParameter(
        ex: Exception,
        name: String?,
        message: String,
        headers: HttpHeaders,
        status: HttpStatusCode,
        request: WebRequest,
    ): ResponseEntity<Any>? {
        val body = problem(HttpStatus.BAD_REQUEST, "Invalid request parameter", listOfNotNull(name?.let { FieldError(it, message) }))
        return handleExceptionInternal(ex, body, headers, status, request)
    }

    private fun problem(status: HttpStatus, detail: String?, errors: List<FieldError> = emptyList()): ProblemDetail =
        ProblemDetail.forStatusAndDetail(status, detail.orEmpty()).apply {
            if (errors.isNotEmpty()) setProperty("errors", errors)
        }
}
