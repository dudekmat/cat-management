package com.github.dudekmat.catmanagement.cat.application.domain.model

import com.github.dudekmat.catmanagement.common.error.BusinessRuleException
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class CatTest {

    private val warsaw = ZoneId.of("Europe/Warsaw")
    private val now = Instant.parse("2026-12-29T12:00:00Z")
    private val food = FedFood(7, "Macs")

    private fun cat(birthDate: String?) =
        Cat(1, 2, CatProfile("Mruczek", null, birthDate?.let(LocalDate::parse), null, null))

    private fun Cat.feedAt(fedAt: Instant) = feed(food, BigDecimal("50"), fedAt, warsaw, now)

    @Test
    fun `feeding copies the food name`() {
        val feeding = cat(null).feedAt(now)
        assertThat(feeding.foodId).isEqualTo(7)
        assertThat(feeding.foodName).isEqualTo("Macs")
    }

    @Test
    fun `feeding cannot be in the future, apart from small clock differences`() {
        cat(null).feedAt(now.plusSeconds(60))
        assertThatThrownBy { cat(null).feedAt(now.plusSeconds(61)) }.isInstanceOf(BusinessRuleException::class.java)
    }

    @Test
    fun `feeding cannot precede birth, judged in the owner's time zone`() {
        cat("2026-06-10").feedAt(Instant.parse("2026-06-09T23:30:00Z"))
        assertThatThrownBy { cat("2026-06-10").feedAt(Instant.parse("2026-06-09T21:30:00Z")) }
            .isInstanceOf(BusinessRuleException::class.java)
    }

    @Test
    fun `birth date cannot move past the first feeding`() {
        val firstFedAt = Instant.parse("2026-06-10T10:00:00Z")
        cat(null).updateProfile(cat("2026-06-10").profile, firstFedAt, warsaw, now)
        assertThatThrownBy { cat(null).updateProfile(cat("2026-06-11").profile, firstFedAt, warsaw, now) }
            .isInstanceOf(BusinessRuleException::class.java)
    }

    @Test
    fun `an unchanged birth date is not judged again in another time zone`() {
        val firstFedAt = Instant.parse("2026-06-09T23:30:00Z")
        val cat = cat("2026-06-10")
        val renamed = cat.profile.copy(name = "Filemon")
        assertThat(cat.updateProfile(renamed, firstFedAt, ZoneId.of("UTC"), now).profile).isEqualTo(renamed)
    }

    @Test
    fun `local days follow clock changes`() {
        fun hours(date: String) = LocalDay(LocalDate.parse(date), warsaw).let { Duration.between(it.start, it.endExclusive).toHours() }
        assertThat(hours("2026-03-29")).isEqualTo(23)
        assertThat(hours("2026-10-25")).isEqualTo(25)
        assertThat(hours("2026-12-29")).isEqualTo(24)
    }
}
