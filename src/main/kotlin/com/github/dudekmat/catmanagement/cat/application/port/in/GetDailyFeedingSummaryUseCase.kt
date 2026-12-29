package com.github.dudekmat.catmanagement.cat.application.port.`in`

import com.github.dudekmat.catmanagement.cat.application.domain.model.FeedingTotal
import com.github.dudekmat.catmanagement.cat.application.domain.model.LocalDay
import com.github.dudekmat.catmanagement.common.error.InvalidInputException
import java.time.LocalDate

interface GetDailyFeedingSummaryUseCase {
    fun getDailySummary(query: DailyFeedingSummaryQuery): FeedingTotal
}

class DailyFeedingSummaryQuery(val ownerId: Long, val catId: Long, val day: LocalDay) {
    init {
        if (day.date < EARLIEST_DATE || day.date > LATEST_DATE) {
            throw InvalidInputException("date", "must be between $EARLIEST_DATE and $LATEST_DATE")
        }
    }

    private companion object {
        val LATEST_DATE: LocalDate = LocalDate.of(9999, 12, 30)
    }
}
