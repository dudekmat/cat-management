package com.github.dudekmat.catmanagement.user.application.domain.model

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.time.Instant

class UserTest {

    private val now = Instant.parse("2026-12-29T12:00:00Z")
    private val user = User(1, Identity.Password("anna", "hash"), "anna", Role.VIEWER)

    private fun User.failTimes(times: Int) = (1..times).fold(this) { user, _ -> user.afterFailedLogin(now) }

    @Test
    fun `fifth consecutive failure locks the account for 15 minutes`() {
        assertThat(user.failTimes(4).isLocked(now)).isFalse()

        val locked = user.failTimes(5)
        assertThat(locked.isLocked(now)).isTrue()
        assertThat(locked.isLocked(now.plusSeconds(15 * 60 - 1))).isTrue()
        assertThat(locked.isLocked(now.plusSeconds(15 * 60))).isFalse()
    }

    @Test
    fun `attempts while locked do not extend the lock`() {
        val locked = user.failTimes(5)
        assertThat(locked.afterFailedLogin(now.plusSeconds(60))).isEqualTo(locked)
    }

    @Test
    fun `an expired lock starts a fresh count`() {
        val later = now.plusSeconds(16 * 60)
        val failedAgain = user.failTimes(5).afterFailedLogin(later)
        assertThat(failedAgain.failedLoginAttempts).isEqualTo(1)
        assertThat(failedAgain.isLocked(later)).isFalse()
    }

    @Test
    fun `success resets the count`() {
        assertThat(user.failTimes(4).afterSuccessfulLogin().failTimes(4).isLocked(now)).isFalse()
    }

    @Test
    fun `only admins can change food`() {
        assertThat(Role.VIEWER.permissions).containsExactly(Permission.FOOD_READ)
        assertThat(Role.ADMIN.permissions).contains(Permission.FOOD_WRITE)
    }
}
