package com.github.dudekmat.catmanagement.food.application.port.`in`

import com.github.dudekmat.catmanagement.food.application.domain.model.FoodType

interface ListFoodTypesUseCase {
    fun listFoodTypes(): List<FoodType>
}
