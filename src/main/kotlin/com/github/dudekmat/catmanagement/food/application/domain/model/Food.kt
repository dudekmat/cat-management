package com.github.dudekmat.catmanagement.food.application.domain.model

import com.github.dudekmat.catmanagement.common.error.BusinessRuleException
import java.math.BigDecimal
import java.time.Instant

data class FoodType(val id: Long, val name: String)

data class Food(
    val id: Long?,
    val details: FoodDetails,
    val createdAt: Instant,
    val modifiedAt: Instant? = null,
)

data class FoodDetails(
    val name: String,
    val type: FoodType,
    val price: BigDecimal,
    val rating: Int?,
    val imageUrl: String?,
    val netMassGrams: BigDecimal?,
    val nutrition: Nutrition,
)

data class Nutrition(
    val proteinPercent: BigDecimal?,
    val carbohydratesPercent: BigDecimal?,
    val fatPercent: BigDecimal?,
) {
    init {
        val sum = listOfNotNull(proteinPercent, carbohydratesPercent, fatPercent).fold(BigDecimal.ZERO, BigDecimal::add)
        if (sum > BigDecimal(100)) {
            throw BusinessRuleException("fatPercent", "protein, carbohydrates and fat cannot exceed 100% together")
        }
    }
}
