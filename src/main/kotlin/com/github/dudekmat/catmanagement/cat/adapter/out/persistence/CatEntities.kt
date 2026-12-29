package com.github.dudekmat.catmanagement.cat.adapter.out.persistence

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate

@Entity
@Table(name = "cat")
class CatEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val ownerId: Long,
    val name: String,
    val breed: String?,
    val birthDate: LocalDate?,
    val weightKg: BigDecimal?,
    val notes: String?,
)

@Entity
@Table(name = "feeding")
class FeedingEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val catId: Long,
    val foodId: Long?,
    val foodName: String,
    val amountGrams: BigDecimal,
    val fedAt: Instant,
)
