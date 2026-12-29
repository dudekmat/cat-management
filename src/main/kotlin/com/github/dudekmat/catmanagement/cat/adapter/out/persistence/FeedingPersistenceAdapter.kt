package com.github.dudekmat.catmanagement.cat.adapter.out.persistence

import com.github.dudekmat.catmanagement.cat.application.domain.model.Feeding
import com.github.dudekmat.catmanagement.cat.application.domain.model.FeedingTotal
import com.github.dudekmat.catmanagement.cat.application.domain.model.LocalDay
import com.github.dudekmat.catmanagement.cat.application.port.out.DeleteFeedingPort
import com.github.dudekmat.catmanagement.cat.application.port.out.LoadFeedingsPort
import com.github.dudekmat.catmanagement.cat.application.port.out.SaveFeedingPort
import com.github.dudekmat.catmanagement.common.PageRequest
import com.github.dudekmat.catmanagement.common.PagedResult
import com.github.dudekmat.catmanagement.common.error.NotFoundException
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Component
import org.springframework.data.domain.PageRequest as SpringPageRequest

@Component
class FeedingPersistenceAdapter(
    private val feedings: FeedingRepository,
) : LoadFeedingsPort, SaveFeedingPort, DeleteFeedingPort {

    override fun loadFeedings(catId: Long, page: PageRequest): PagedResult<Feeding> {
        val newestFirst = Sort.by(Sort.Direction.DESC, "fedAt", "id")
        val found = feedings.findByCatId(catId, SpringPageRequest.of(page.page, page.size, newestFirst))
        return PagedResult(found.content.map { it.toDomain() }, page.page, page.size, found.totalElements)
    }

    override fun loadFirstFedAt(catId: Long) = feedings.findFirstFedAt(catId)

    override fun sumFeedings(catId: Long, day: LocalDay): FeedingTotal =
        feedings.sumBetween(catId, day.start, day.endExclusive).let { FeedingTotal(it.feedingCount, it.totalGrams) }

    override fun saveFeeding(feeding: Feeding): Feeding = try {
        feedings.saveAndFlush(feeding.toEntity()).toDomain()
    } catch (_: DataIntegrityViolationException) {
        throw NotFoundException("Food")
    }

    override fun deleteFeeding(catId: Long, feedingId: Long) = feedings.deleteFromCat(feedingId, catId) > 0

    private fun FeedingEntity.toDomain() = Feeding(id, catId, foodId, foodName, amountGrams, fedAt)

    private fun Feeding.toEntity() = FeedingEntity(id, catId, foodId, foodName, amountGrams, fedAt)
}
