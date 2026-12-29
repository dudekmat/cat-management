package com.github.dudekmat.catmanagement.food.application.port.`in`

import com.github.dudekmat.catmanagement.food.application.domain.model.Food

interface CreateFoodUseCase {
    fun createFood(command: FoodDetailsCommand): Food
}
