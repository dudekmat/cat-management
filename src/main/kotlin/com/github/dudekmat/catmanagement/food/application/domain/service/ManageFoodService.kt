package com.github.dudekmat.catmanagement.food.application.domain.service

import com.github.dudekmat.catmanagement.common.UseCase
import com.github.dudekmat.catmanagement.common.error.BusinessRuleException
import com.github.dudekmat.catmanagement.common.error.NotFoundException
import com.github.dudekmat.catmanagement.food.application.domain.model.Food
import com.github.dudekmat.catmanagement.food.application.domain.model.FoodDetails
import com.github.dudekmat.catmanagement.food.application.domain.model.Nutrition
import com.github.dudekmat.catmanagement.food.application.port.`in`.CreateFoodUseCase
import com.github.dudekmat.catmanagement.food.application.port.`in`.DeleteFoodUseCase
import com.github.dudekmat.catmanagement.food.application.port.`in`.FoodDetailsCommand
import com.github.dudekmat.catmanagement.food.application.port.`in`.UpdateFoodUseCase
import com.github.dudekmat.catmanagement.food.application.port.out.DeleteFoodPort
import com.github.dudekmat.catmanagement.food.application.port.out.LoadFoodPort
import com.github.dudekmat.catmanagement.food.application.port.out.LoadFoodTypesPort
import com.github.dudekmat.catmanagement.food.application.port.out.SaveFoodPort
import org.springframework.transaction.annotation.Transactional
import java.time.Clock

@UseCase
@Transactional
class ManageFoodService(
    private val loadFood: LoadFoodPort,
    private val loadFoodTypes: LoadFoodTypesPort,
    private val saveFood: SaveFoodPort,
    private val deleteFood: DeleteFoodPort,
    private val clock: Clock,
) : CreateFoodUseCase, UpdateFoodUseCase, DeleteFoodUseCase {

    override fun createFood(command: FoodDetailsCommand): Food =
        saveFood.saveFood(Food(id = null, details = command.toDetails(), createdAt = clock.instant()))

    override fun updateFood(id: Long, command: FoodDetailsCommand): Food {
        val food = loadFood.loadAndLockFood(id) ?: throw NotFoundException("Food")
        return saveFood.saveFood(food.copy(details = command.toDetails(), modifiedAt = clock.instant()))
    }

    override fun deleteFood(id: Long) {
        if (!deleteFood.deleteFood(id)) throw NotFoundException("Food")
    }

    private fun FoodDetailsCommand.toDetails() = FoodDetails(
        name = name,
        type = loadFoodTypes.loadFoodType(typeId) ?: throw BusinessRuleException("typeId", "does not exist"),
        price = price,
        rating = rating,
        imageUrl = imageUrl,
        netMassGrams = netMassGrams,
        nutrition = Nutrition(proteinPercent, carbohydratesPercent, fatPercent),
    )
}
