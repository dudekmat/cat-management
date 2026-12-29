package com.github.dudekmat.catmanagement.cat.application.port.`in`

import com.github.dudekmat.catmanagement.common.error.InvalidInputException
import com.github.dudekmat.catmanagement.common.validation.StorableText
import com.github.dudekmat.catmanagement.common.validation.validateSelf
import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.Digits
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import java.math.BigDecimal
import java.time.LocalDate
import java.time.ZoneId

class CatProfileCommand(
    name: String,
    breed: String?,
    val birthDate: LocalDate?,
    @field:DecimalMin("0.01") @field:Digits(integer = 2, fraction = 2) val weightKg: BigDecimal?,
    notes: String?,
    val zone: ZoneId,
) {
    @field:NotBlank
    @field:Size(max = 50)
    @field:StorableText
    val name: String = name.trim()

    @field:Size(max = 50)
    @field:StorableText
    val breed: String? = breed?.trim()?.ifEmpty { null }

    @field:Size(max = 1000)
    @field:StorableText
    val notes: String? = notes?.trim()?.ifEmpty { null }

    init {
        validateSelf(this)
        if (birthDate != null && birthDate < EARLIEST_DATE) {
            throw InvalidInputException("birthDate", "must be $EARLIEST_DATE or later")
        }
    }
}

val EARLIEST_DATE: LocalDate = LocalDate.of(1970, 1, 1)
