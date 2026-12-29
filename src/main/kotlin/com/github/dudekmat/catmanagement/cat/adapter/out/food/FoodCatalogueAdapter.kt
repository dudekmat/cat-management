package com.github.dudekmat.catmanagement.cat.adapter.out.food

import com.github.dudekmat.catmanagement.cat.application.domain.model.FedFood
import com.github.dudekmat.catmanagement.cat.application.port.out.LoadFedFoodPort
import com.github.dudekmat.catmanagement.food.application.port.`in`.GetFoodUseCase
import org.springframework.stereotype.Component

@Component
class FoodCatalogueAdapter(private val getFood: GetFoodUseCase) : LoadFedFoodPort {
    override fun loadFedFood(foodId: Long) = FedFood(foodId, getFood.getFood(foodId).details.name)
}
