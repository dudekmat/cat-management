package com.github.dudekmat.catmanagement.cat.application.port.out

import com.github.dudekmat.catmanagement.cat.application.domain.model.FedFood
import com.github.dudekmat.catmanagement.cat.application.domain.model.Feeding
import com.github.dudekmat.catmanagement.cat.application.domain.model.FeedingTotal
import com.github.dudekmat.catmanagement.cat.application.domain.model.LocalDay
import com.github.dudekmat.catmanagement.common.PageRequest
import com.github.dudekmat.catmanagement.common.PagedResult
import java.time.Instant

interface LoadFeedingsPort {
    fun loadFeedings(catId: Long, page: PageRequest): PagedResult<Feeding>
    fun loadFirstFedAt(catId: Long): Instant?
    fun sumFeedings(catId: Long, day: LocalDay): FeedingTotal
}

interface SaveFeedingPort {
    fun saveFeeding(feeding: Feeding): Feeding
}

interface DeleteFeedingPort {
    fun deleteFeeding(catId: Long, feedingId: Long): Boolean
}

interface LoadFedFoodPort {
    fun loadFedFood(foodId: Long): FedFood
}
