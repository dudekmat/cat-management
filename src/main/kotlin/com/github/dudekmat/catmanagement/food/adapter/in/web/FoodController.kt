package com.github.dudekmat.catmanagement.food.adapter.`in`.web

import com.github.dudekmat.catmanagement.common.DEFAULT_PAGE_SIZE
import com.github.dudekmat.catmanagement.common.PageRequest
import com.github.dudekmat.catmanagement.common.PagedResult
import com.github.dudekmat.catmanagement.food.application.port.`in`.CreateFoodUseCase
import com.github.dudekmat.catmanagement.food.application.port.`in`.DeleteFoodUseCase
import com.github.dudekmat.catmanagement.food.application.port.`in`.FoodSort
import com.github.dudekmat.catmanagement.food.application.port.`in`.GetFoodUseCase
import com.github.dudekmat.catmanagement.food.application.port.`in`.ListFoodTypesUseCase
import com.github.dudekmat.catmanagement.food.application.port.`in`.SearchFoodsQuery
import com.github.dudekmat.catmanagement.food.application.port.`in`.SearchFoodsUseCase
import com.github.dudekmat.catmanagement.food.application.port.`in`.UpdateFoodUseCase
import org.springframework.http.HttpStatus
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

private const val CAN_READ = "hasAuthority('FOOD_READ')"
private const val CAN_WRITE = "hasAuthority('FOOD_WRITE')"

@RestController
@RequestMapping("/api")
@PreAuthorize(CAN_READ)
class FoodController(
    private val searchFoods: SearchFoodsUseCase,
    private val getFood: GetFoodUseCase,
    private val listFoodTypes: ListFoodTypesUseCase,
    private val createFood: CreateFoodUseCase,
    private val updateFood: UpdateFoodUseCase,
    private val deleteFood: DeleteFoodUseCase,
) {
    @GetMapping("/foods")
    fun search(
        @RequestParam(required = false) name: String?,
        @RequestParam(required = false) typeId: Long?,
        @RequestParam(defaultValue = "NAME") sort: FoodSort,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "$DEFAULT_PAGE_SIZE") size: Int,
    ): PagedResult<FoodResponse> =
        searchFoods.searchFoods(SearchFoodsQuery(name, typeId, sort, PageRequest(page, size))).map { it.toResponse() }

    @GetMapping("/foods/{id}")
    fun get(@PathVariable id: Long) = getFood.getFood(id).toResponse()

    @GetMapping("/food-types")
    fun types() = listFoodTypes.listFoodTypes().map { it.toResponse() }

    @PostMapping("/foods")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize(CAN_WRITE)
    fun create(@RequestBody body: FoodRequest) = createFood.createFood(body.toCommand()).toResponse()

    @PutMapping("/foods/{id}")
    @PreAuthorize(CAN_WRITE)
    fun update(@PathVariable id: Long, @RequestBody body: FoodRequest) =
        updateFood.updateFood(id, body.toCommand()).toResponse()

    @DeleteMapping("/foods/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize(CAN_WRITE)
    fun delete(@PathVariable id: Long) = deleteFood.deleteFood(id)
}
