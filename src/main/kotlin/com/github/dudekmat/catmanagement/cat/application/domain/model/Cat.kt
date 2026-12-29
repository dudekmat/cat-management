package com.github.dudekmat.catmanagement.cat.application.domain.model

import com.github.dudekmat.catmanagement.common.error.BusinessRuleException
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

data class Cat(
    val id: Long?,
    val ownerId: Long,
    val profile: CatProfile,
) {
    fun updateProfile(profile: CatProfile, firstFedAt: Instant?, zone: ZoneId, now: Instant): Cat {
        if (profile.birthDate != null && profile.birthDate != this.profile.birthDate) {
            profile.requireBornBy(LocalDate.ofInstant(now, zone))
            if (firstFedAt != null && firstFedAt.atZone(zone).toLocalDate() < profile.birthDate) {
                throw BusinessRuleException("birthDate", "cannot be after the first logged feeding")
            }
        }
        return copy(profile = profile)
    }

    fun feed(food: FedFood, amountGrams: BigDecimal, fedAt: Instant, zone: ZoneId, now: Instant): Feeding {
        if (fedAt > now.plusSeconds(CLOCK_SKEW_SECONDS)) {
            throw BusinessRuleException("fedAt", "cannot be in the future")
        }
        if (profile.birthDate != null && fedAt.atZone(zone).toLocalDate() < profile.birthDate) {
            throw BusinessRuleException("fedAt", "cannot be before the cat was born")
        }
        return Feeding(
            id = null,
            catId = checkNotNull(id),
            foodId = food.id,
            foodName = food.name,
            amountGrams = amountGrams,
            fedAt = fedAt,
        )
    }

    companion object {
        fun create(ownerId: Long, profile: CatProfile, zone: ZoneId, now: Instant): Cat {
            profile.requireBornBy(LocalDate.ofInstant(now, zone))
            return Cat(id = null, ownerId = ownerId, profile = profile)
        }

        private const val CLOCK_SKEW_SECONDS = 60L
    }
}

data class CatProfile(
    val name: String,
    val breed: String?,
    val birthDate: LocalDate?,
    val weightKg: BigDecimal?,
    val notes: String?,
) {
    fun requireBornBy(today: LocalDate) {
        if (birthDate != null && birthDate > today) {
            throw BusinessRuleException("birthDate", "cannot be in the future")
        }
    }
}
