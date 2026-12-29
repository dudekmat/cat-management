package com.github.dudekmat.catmanagement.user.application.port.`in`

import com.github.dudekmat.catmanagement.common.error.InvalidInputException
import com.github.dudekmat.catmanagement.common.validation.validateSelf
import com.github.dudekmat.catmanagement.user.application.domain.model.User
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size

interface RegisterUserUseCase {
    fun register(command: RegisterUserCommand): User
}

class RegisterUserCommand(username: String, val password: String) {

    @field:Size(min = 3, max = 50)
    @field:Pattern(regexp = "[a-z0-9._-]*", message = "may contain only letters, digits, dots, dashes and underscores")
    val username: String = normalizeUsername(username)

    init {
        validateSelf(this)
        if (password.isBlank()) throw InvalidInputException("password", "must not be blank")
        if (password.length < MIN_PASSWORD_LENGTH || password.toByteArray().size > MAX_PASSWORD_BYTES) {
            throw InvalidInputException("password", "must be at least $MIN_PASSWORD_LENGTH characters and at most $MAX_PASSWORD_BYTES bytes")
        }
    }
}

private const val MIN_PASSWORD_LENGTH = 8
private const val MAX_PASSWORD_BYTES = 72

fun normalizeUsername(username: String) = username.trim().lowercase()
