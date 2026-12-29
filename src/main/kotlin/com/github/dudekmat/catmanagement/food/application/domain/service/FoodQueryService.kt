package com.github.dudekmat.catmanagement.food.application.domain.service

import com.github.dudekmat.catmanagement.common.UseCase
import com.github.dudekmat.catmanagement.common.error.NotFoundException
import com.github.dudekmat.catmanagement.food.application.port.`in`.GetFoodUseCase
import com.github.dudekmat.catmanagement.food.application.port.`in`.ListFoodTypesUseCase
import com.github.dudekmat.catmanagement.food.application.port.`in`.SearchFoodsQuery
import com.github.dudekmat.catmanagement.food.application.port.`in`.SearchFoodsUseCase
import com.github.dudekmat.catmanagement.food.application.port.out.LoadFoodPort
import com.github.dudekmat.catmanagement.food.application.port.out.LoadFoodTypesPort
import com.github.dudekmat.catmanagement.food.application.port.out.SearchFoodsPort
import org.springframework.transaction.annotation.Transactional

@UseCase
@Transactional(readOnly = true)
class FoodQueryService(
    private val loadFood: LoadFoodPort,
    private val searchFoods: SearchFoodsPort,
    private val loadFoodTypes: LoadFoodTypesPort,
) : GetFoodUseCase, SearchFoodsUseCase, ListFoodTypesUseCase {

    override fun getFood(id: Long) = loadFood.loadFood(id) ?: throw NotFoundException("Food")

    override fun searchFoods(query: SearchFoodsQuery) = searchFoods.searchFoods(query)

    override fun listFoodTypes() = loadFoodTypes.loadFoodTypes()
}
