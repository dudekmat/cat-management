package com.github.dudekmat.catmanagement.food.adapter.out.persistence

import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.Instant

@Entity
@Table(name = "food_type")
class FoodTypeEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val name: String,
)

@Entity
@Table(name = "food")
class FoodEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val name: String,
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "type_id")
    val type: FoodTypeEntity,
    val price: BigDecimal,
    val rating: Int?,
    val imageUrl: String?,
    val netMassGrams: BigDecimal?,
    val proteinPercent: BigDecimal?,
    val carbohydratesPercent: BigDecimal?,
    val fatPercent: BigDecimal?,
    val createdAt: Instant,
    val modifiedAt: Instant?,
)
