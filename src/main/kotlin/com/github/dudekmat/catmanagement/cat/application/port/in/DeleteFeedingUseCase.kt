package com.github.dudekmat.catmanagement.cat.application.port.`in`

interface DeleteFeedingUseCase {
    fun deleteFeeding(ownerId: Long, catId: Long, feedingId: Long)
}
