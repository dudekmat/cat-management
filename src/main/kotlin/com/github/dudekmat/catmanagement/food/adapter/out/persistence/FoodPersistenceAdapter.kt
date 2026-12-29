package com.github.dudekmat.catmanagement.food.adapter.out.persistence

import com.github.dudekmat.catmanagement.common.PagedResult
import com.github.dudekmat.catmanagement.food.application.domain.model.Food
import com.github.dudekmat.catmanagement.food.application.domain.model.FoodDetails
import com.github.dudekmat.catmanagement.food.application.domain.model.FoodType
import com.github.dudekmat.catmanagement.food.application.domain.model.Nutrition
import com.github.dudekmat.catmanagement.food.application.port.`in`.FoodSort
import com.github.dudekmat.catmanagement.food.application.port.`in`.SearchFoodsQuery
import com.github.dudekmat.catmanagement.food.application.port.out.DeleteFoodPort
import com.github.dudekmat.catmanagement.food.application.port.out.LoadFoodPort
import com.github.dudekmat.catmanagement.food.application.port.out.LoadFoodTypesPort
import com.github.dudekmat.catmanagement.food.application.port.out.SaveFoodPort
import com.github.dudekmat.catmanagement.food.application.port.out.SearchFoodsPort
import jakarta.persistence.EntityManager
import org.springframework.data.domain.Sort
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Component

@Component
class FoodPersistenceAdapter(
    private val foods: FoodRepository,
    private val types: FoodTypeRepository,
    private val entityManager: EntityManager,
) : LoadFoodPort, SearchFoodsPort, SaveFoodPort, DeleteFoodPort, LoadFoodTypesPort {

    override fun loadFood(id: Long) = foods.findWithType(id)?.toDomain()

    override fun loadAndLockFood(id: Long) = foods.findAndLock(id)?.toDomain()

    override fun searchFoods(query: SearchFoodsQuery): PagedResult<Food> {
        val filters = buildMap {
            query.name?.let { put("name", "%${it.escapeLike()}%") }
            query.typeId?.let { put("typeId", it) }
        }
        val conditions = buildList {
            if ("name" in filters) add("lower(f.name) like lower(:name) escape '!'")
            if ("typeId" in filters) add("f.type.id = :typeId")
        }
        val where = if (conditions.isEmpty()) "" else conditions.joinToString(" and ", prefix = " where ")

        val items = entityManager
            .createQuery("select f from FoodEntity f join fetch f.type$where order by ${query.sort.orderBy()}", FoodEntity::class.java)
            .setFirstResult(query.page.offset)
            .setMaxResults(query.page.size)
        val total = entityManager.createQuery("select count(f) from FoodEntity f$where", Long::class.javaObjectType)
        filters.forEach { (name, value) ->
            items.setParameter(name, value)
            total.setParameter(name, value)
        }
        return PagedResult(
            items = items.resultList.map { it.toDomain() },
            page = query.page.page,
            size = query.page.size,
            totalItems = total.singleResult,
        )
    }

    override fun saveFood(food: Food) = foods.save(food.toEntity()).toDomain()

    override fun deleteFood(id: Long) = foods.deleteAndCount(id) > 0

    override fun loadFoodType(id: Long) = types.findByIdOrNull(id)?.toDomain()

    override fun loadFoodTypes() = types.findAll(Sort.by("name")).map { it.toDomain() }

    private fun FoodSort.orderBy() = when (this) {
        FoodSort.NAME -> "lower(f.name), f.id"
        FoodSort.PRICE_ASC -> "f.price, f.id"
        FoodSort.PRICE_DESC -> "f.price desc, f.id"
        FoodSort.RATING -> "f.rating desc nulls last, f.id"
        FoodSort.NEWEST -> "f.createdAt desc, f.id desc"
    }

    private fun String.escapeLike() = replace("!", "!!").replace("%", "!%").replace("_", "!_")

    private fun FoodTypeEntity.toDomain() = FoodType(checkNotNull(id), name)

    private fun FoodEntity.toDomain() = Food(
        id = id,
        details = FoodDetails(
            name = name,
            type = type.toDomain(),
            price = price,
            rating = rating,
            imageUrl = imageUrl,
            netMassGrams = netMassGrams,
            nutrition = Nutrition(proteinPercent, carbohydratesPercent, fatPercent),
        ),
        createdAt = createdAt,
        modifiedAt = modifiedAt,
    )

    private fun Food.toEntity() = FoodEntity(
        id = id,
        name = details.name,
        type = types.getReferenceById(details.type.id),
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
}
