package com.github.dudekmat.catmanagement.common.validation

import com.github.dudekmat.catmanagement.common.error.FieldError
import com.github.dudekmat.catmanagement.common.error.InvalidInputException
import jakarta.validation.Validation
import jakarta.validation.Validator
import org.hibernate.validator.HibernateValidator
import java.util.Locale

private val validator: Validator = Validation.byProvider(HibernateValidator::class.java)
    .configure()
    .defaultLocale(Locale.ENGLISH)
    .buildValidatorFactory()
    .validator

fun validateSelf(input: Any) {
    val errors = validator.validate(input)
        .map { FieldError(it.propertyPath.toString(), it.message) }
        .sortedBy { it.field }
    if (errors.isNotEmpty()) throw InvalidInputException(errors)
}
