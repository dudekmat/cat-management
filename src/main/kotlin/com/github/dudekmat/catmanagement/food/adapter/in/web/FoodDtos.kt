package com.github.dudekmat.catmanagement.food.adapter.`in`.web

import com.github.dudekmat.catmanagement.food.application.domain.model.Food
import com.github.dudekmat.catmanagement.food.application.domain.model.FoodType
import com.github.dudekmat.catmanagement.food.application.port.`in`.FoodDetailsCommand
import java.math.BigDecimal
import java.time.Instant

data class FoodRequest(
    val name: String,
    val typeId: Long,
    val price: BigDecimal,
    val rating: Int?,
    val imageUrl: String?,
    val netMassGrams: BigDecimal?,
    val proteinPercent: BigDecimal?,
    val carbohydratesPercent: BigDecimal?,
    val fatPercent: BigDecimal?,
) {
    fun toCommand() = FoodDetailsCommand(
        name, typeId, price, rating, imageUrl, netMassGrams, proteinPercent, carbohydratesPercent, fatPercent,
    )
}

data class FoodTypeResponse(val id: Long, val name: String)

data class FoodResponse(
    val id: Long,
    val name: String,
    val type: FoodTypeResponse,
    val price: BigDecimal,
    val rating: Int?,
    val imageUrl: String?,
    val netMassGrams: BigDecimal?,
    val proteinPercent: BigDecimal?,
    val carbohydratesPercent: BigDecimal?,
    val fatPercent: BigDecimal?,
    val createdAt: Instant,
    val modifiedAt: Instant?,
)

fun FoodType.toResponse() = FoodTypeResponse(id, name)

fun Food.toResponse() = FoodResponse(
    id = checkNotNull(id),
    name = details.name,
    type = details.type.toResponse(),
    price = details.price,
    rating = details.rating,
    imageUrl = details.imageUrl,
    netMassGrams = details.netMassGrams,
    proteinPercent = details.nutrition.proteinPercent,
    carbohydratesPercent = details.nutrition.carbohydratesPercent,
    fatPercent = details.nutrition.fatPercent,
    createdAt = createdAt,
    modifiedAt = modifiedAt,
)
