package com.github.dudekmat.catmanagement.food.application.port.out

import com.github.dudekmat.catmanagement.common.PagedResult
import com.github.dudekmat.catmanagement.food.application.domain.model.Food
import com.github.dudekmat.catmanagement.food.application.domain.model.FoodType
import com.github.dudekmat.catmanagement.food.application.port.`in`.SearchFoodsQuery

interface LoadFoodPort {
    fun loadFood(id: Long): Food?

    fun loadAndLockFood(id: Long): Food?
}

interface SearchFoodsPort {
    fun searchFoods(query: SearchFoodsQuery): PagedResult<Food>
}

interface SaveFoodPort {
    fun saveFood(food: Food): Food
}

interface DeleteFoodPort {
    fun deleteFood(id: Long): Boolean
}

interface LoadFoodTypesPort {
    fun loadFoodType(id: Long): FoodType?
    fun loadFoodTypes(): List<FoodType>
}
