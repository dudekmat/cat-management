package com.github.dudekmat.catmanagement.cat.adapter.`in`.web

import com.github.dudekmat.catmanagement.cat.application.domain.model.Feeding
import com.github.dudekmat.catmanagement.cat.application.domain.model.LocalDay
import com.github.dudekmat.catmanagement.cat.application.port.`in`.DailyFeedingSummaryQuery
import com.github.dudekmat.catmanagement.cat.application.port.`in`.DeleteFeedingUseCase
import com.github.dudekmat.catmanagement.cat.application.port.`in`.GetDailyFeedingSummaryUseCase
import com.github.dudekmat.catmanagement.cat.application.port.`in`.ListFeedingsUseCase
import com.github.dudekmat.catmanagement.cat.application.port.`in`.LogFeedingCommand
import com.github.dudekmat.catmanagement.cat.application.port.`in`.LogFeedingUseCase
import com.github.dudekmat.catmanagement.common.DEFAULT_PAGE_SIZE
import com.github.dudekmat.catmanagement.common.PageRequest
import com.github.dudekmat.catmanagement.common.PagedResult
import com.github.dudekmat.catmanagement.common.security.AppPrincipal
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@RestController
@RequestMapping("/api/cats/{catId}/feedings")
class FeedingController(
    private val listFeedings: ListFeedingsUseCase,
    private val logFeeding: LogFeedingUseCase,
    private val deleteFeeding: DeleteFeedingUseCase,
    private val getDailySummary: GetDailyFeedingSummaryUseCase,
) {
    @GetMapping
    fun list(
        @AuthenticationPrincipal principal: AppPrincipal,
        @PathVariable catId: Long,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "$DEFAULT_PAGE_SIZE") size: Int,
    ): PagedResult<FeedingResponse> =
        listFeedings.listFeedings(principal.userId, catId, PageRequest(page, size)).map { it.toResponse() }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun log(
        @AuthenticationPrincipal principal: AppPrincipal,
        @PathVariable catId: Long,
        @RequestBody body: FeedingRequest,
    ) = logFeeding.logFeeding(
        LogFeedingCommand(principal.userId, catId, body.foodId, body.amountGrams, body.fedAt, body.zone),
    ).toResponse()

    @DeleteMapping("/{feedingId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun delete(
        @AuthenticationPrincipal principal: AppPrincipal,
        @PathVariable catId: Long,
        @PathVariable feedingId: Long,
    ) = deleteFeeding.deleteFeeding(principal.userId, catId, feedingId)

    @GetMapping("/daily-summary")
    fun dailySummary(
        @AuthenticationPrincipal principal: AppPrincipal,
        @PathVariable catId: Long,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) date: LocalDate,
        @RequestParam zone: ZoneId,
    ): DailySummaryResponse {
        val total = getDailySummary.getDailySummary(
            DailyFeedingSummaryQuery(principal.userId, catId, LocalDay(date, zone)),
        )
        return DailySummaryResponse(date, zone, total.feedingCount, total.totalGrams)
    }
}

data class FeedingRequest(
    val foodId: Long,
    val amountGrams: BigDecimal,
    val fedAt: Instant,
    val zone: ZoneId,
)

data class FeedingResponse(
    val id: Long,
    val foodId: Long?,
    val foodName: String,
    val amountGrams: BigDecimal,
    val fedAt: Instant,
)

data class DailySummaryResponse(
    val date: LocalDate,
    val zone: ZoneId,
    val feedingCount: Long,
    val totalGrams: BigDecimal,
)

private fun Feeding.toResponse() = FeedingResponse(checkNotNull(id), foodId, foodName, amountGrams, fedAt)
