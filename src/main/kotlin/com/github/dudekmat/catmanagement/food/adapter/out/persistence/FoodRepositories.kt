package com.github.dudekmat.catmanagement.food.adapter.out.persistence

import jakarta.persistence.LockModeType
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Lock
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query

interface FoodTypeRepository : JpaRepository<FoodTypeEntity, Long>

interface FoodRepository : JpaRepository<FoodEntity, Long> {

    @Query("select f from FoodEntity f join fetch f.type where f.id = :id")
    fun findWithType(id: Long): FoodEntity?

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select f from FoodEntity f where f.id = :id")
    fun findAndLock(id: Long): FoodEntity?

    @Modifying
    @Query("delete from FoodEntity f where f.id = :id")
    fun deleteAndCount(id: Long): Int
}
