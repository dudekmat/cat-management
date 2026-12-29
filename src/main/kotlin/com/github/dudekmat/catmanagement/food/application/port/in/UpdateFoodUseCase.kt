package com.github.dudekmat.catmanagement.food.application.port.`in`

import com.github.dudekmat.catmanagement.food.application.domain.model.Food

interface UpdateFoodUseCase {
    fun updateFood(id: Long, command: FoodDetailsCommand): Food
}
