package com.github.dudekmat.catmanagement.common.error

data class FieldError(val field: String, val message: String)

class InvalidInputException(val errors: List<FieldError>) :
    RuntimeException(errors.joinToString { "${it.field}: ${it.message}" }) {
    constructor(field: String, message: String) : this(listOf(FieldError(field, message)))
}

class BusinessRuleException(val field: String, message: String) : RuntimeException(message)

class NotFoundException(resource: String) : RuntimeException("$resource not found")

class ConflictException(val field: String, message: String) : RuntimeException(message)

class AccountChangedException : RuntimeException("Another account has signed in. Check who is signed in and try again.")

class InvalidCredentialsException : RuntimeException("Invalid username or password")
