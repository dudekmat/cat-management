package com.github.dudekmat.catmanagement.cat.application.port.`in`

import com.github.dudekmat.catmanagement.cat.application.domain.model.Cat
import com.github.dudekmat.catmanagement.common.PageRequest
import com.github.dudekmat.catmanagement.common.PagedResult

interface GetCatsUseCase {
    fun getCat(ownerId: Long, catId: Long): Cat
    fun listCats(ownerId: Long, page: PageRequest): PagedResult<Cat>
}
