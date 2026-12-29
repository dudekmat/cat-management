package com.github.dudekmat.catmanagement.cat.application.port.`in`

import com.github.dudekmat.catmanagement.cat.application.domain.model.Feeding
import com.github.dudekmat.catmanagement.common.error.InvalidInputException
import com.github.dudekmat.catmanagement.common.validation.validateSelf
import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.Digits
import java.math.BigDecimal
import java.time.Instant
import java.time.ZoneId
import java.time.temporal.ChronoUnit

interface LogFeedingUseCase {
    fun logFeeding(command: LogFeedingCommand): Feeding
}

class LogFeedingCommand(
    val ownerId: Long,
    val catId: Long,
    val foodId: Long,
    @field:DecimalMin("0.1") @field:Digits(integer = 4, fraction = 1) val amountGrams: BigDecimal,
    fedAt: Instant,
    val zone: ZoneId,
) {
    val fedAt: Instant = fedAt.truncatedTo(ChronoUnit.MICROS)

    init {
        validateSelf(this)
        if (this.fedAt < Instant.EPOCH) throw InvalidInputException("fedAt", "must be $EARLIEST_DATE or later")
    }
}
