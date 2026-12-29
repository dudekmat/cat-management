package com.github.dudekmat.catmanagement.food.application.port.`in`

import com.github.dudekmat.catmanagement.food.application.domain.model.Food

interface GetFoodUseCase {
    fun getFood(id: Long): Food
}
