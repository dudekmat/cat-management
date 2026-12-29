package com.github.dudekmat.catmanagement.cat.application.port.`in`

import com.github.dudekmat.catmanagement.cat.application.domain.model.Feeding
import com.github.dudekmat.catmanagement.common.PageRequest
import com.github.dudekmat.catmanagement.common.PagedResult

interface ListFeedingsUseCase {
    fun listFeedings(ownerId: Long, catId: Long, page: PageRequest): PagedResult<Feeding>
}
