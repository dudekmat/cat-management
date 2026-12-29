package com.github.dudekmat.catmanagement.cat.application.domain.service

import com.github.dudekmat.catmanagement.cat.application.domain.model.Feeding
import com.github.dudekmat.catmanagement.cat.application.domain.model.FeedingTotal
import com.github.dudekmat.catmanagement.cat.application.port.`in`.DailyFeedingSummaryQuery
import com.github.dudekmat.catmanagement.cat.application.port.`in`.DeleteFeedingUseCase
import com.github.dudekmat.catmanagement.cat.application.port.`in`.GetDailyFeedingSummaryUseCase
import com.github.dudekmat.catmanagement.cat.application.port.`in`.ListFeedingsUseCase
import com.github.dudekmat.catmanagement.cat.application.port.`in`.LogFeedingCommand
import com.github.dudekmat.catmanagement.cat.application.port.`in`.LogFeedingUseCase
import com.github.dudekmat.catmanagement.cat.application.port.out.DeleteFeedingPort
import com.github.dudekmat.catmanagement.cat.application.port.out.LoadCatPort
import com.github.dudekmat.catmanagement.cat.application.port.out.LoadFedFoodPort
import com.github.dudekmat.catmanagement.cat.application.port.out.LoadFeedingsPort
import com.github.dudekmat.catmanagement.cat.application.port.out.SaveFeedingPort
import com.github.dudekmat.catmanagement.common.PageRequest
import com.github.dudekmat.catmanagement.common.PagedResult
import com.github.dudekmat.catmanagement.common.UseCase
import com.github.dudekmat.catmanagement.common.error.NotFoundException
import org.springframework.transaction.annotation.Transactional
import java.time.Clock

@UseCase
@Transactional
class FeedingService(
    private val loadCat: LoadCatPort,
    private val loadFedFood: LoadFedFoodPort,
    private val loadFeedings: LoadFeedingsPort,
    private val saveFeeding: SaveFeedingPort,
    private val deleteFeeding: DeleteFeedingPort,
    private val clock: Clock,
) : LogFeedingUseCase, DeleteFeedingUseCase, ListFeedingsUseCase, GetDailyFeedingSummaryUseCase {

    override fun logFeeding(command: LogFeedingCommand): Feeding {
        val cat = loadCat.loadAndLockCat(command.ownerId, command.catId) ?: throw NotFoundException("Cat")
        val food = loadFedFood.loadFedFood(command.foodId)
        return saveFeeding.saveFeeding(
            cat.feed(food, command.amountGrams, command.fedAt, command.zone, clock.instant()),
        )
    }

    override fun deleteFeeding(ownerId: Long, catId: Long, feedingId: Long) {
        requireOwnCat(ownerId, catId)
        if (!deleteFeeding.deleteFeeding(catId, feedingId)) throw NotFoundException("Feeding")
    }

    @Transactional(readOnly = true)
    override fun listFeedings(ownerId: Long, catId: Long, page: PageRequest): PagedResult<Feeding> {
        requireOwnCat(ownerId, catId)
        return loadFeedings.loadFeedings(catId, page)
    }

    @Transactional(readOnly = true)
    override fun getDailySummary(query: DailyFeedingSummaryQuery): FeedingTotal {
        requireOwnCat(query.ownerId, query.catId)
        return loadFeedings.sumFeedings(query.catId, query.day)
    }

    private fun requireOwnCat(ownerId: Long, catId: Long) {
        loadCat.loadCat(ownerId, catId) ?: throw NotFoundException("Cat")
    }
}
