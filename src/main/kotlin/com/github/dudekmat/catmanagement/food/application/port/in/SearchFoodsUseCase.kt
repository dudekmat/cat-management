package com.github.dudekmat.catmanagement.food.application.port.`in`

import com.github.dudekmat.catmanagement.common.PageRequest
import com.github.dudekmat.catmanagement.common.PagedResult
import com.github.dudekmat.catmanagement.common.validation.StorableText
import com.github.dudekmat.catmanagement.common.validation.validateSelf
import com.github.dudekmat.catmanagement.food.application.domain.model.Food
import jakarta.validation.constraints.Size

interface SearchFoodsUseCase {
    fun searchFoods(query: SearchFoodsQuery): PagedResult<Food>
}

enum class FoodSort { NAME, PRICE_ASC, PRICE_DESC, RATING, NEWEST }

class SearchFoodsQuery(name: String?, val typeId: Long?, val sort: FoodSort, val page: PageRequest) {

    @field:Size(max = 100)
    @field:StorableText
    val name: String? = name?.trim()?.ifEmpty { null }

    init {
        validateSelf(this)
    }
}
