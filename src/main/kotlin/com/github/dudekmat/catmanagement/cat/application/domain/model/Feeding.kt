package com.github.dudekmat.catmanagement.cat.application.domain.model

import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

data class FedFood(val id: Long, val name: String)

data class Feeding(
    val id: Long?,
    val catId: Long,
    val foodId: Long?,
    val foodName: String,
    val amountGrams: BigDecimal,
    val fedAt: Instant,
)

data class LocalDay(val date: LocalDate, val zone: ZoneId) {
    val start: Instant get() = date.atStartOfDay(zone).toInstant()
    val endExclusive: Instant get() = date.plusDays(1).atStartOfDay(zone).toInstant()
}

data class FeedingTotal(val feedingCount: Long, val totalGrams: BigDecimal)
