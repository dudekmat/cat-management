package com.github.dudekmat.catmanagement.user.application.domain.model

import java.time.Duration
import java.time.Instant

enum class Permission { FOOD_READ, FOOD_WRITE }

enum class Role(val permissions: Set<Permission>) {
    VIEWER(setOf(Permission.FOOD_READ)),
    ADMIN(setOf(Permission.FOOD_READ, Permission.FOOD_WRITE)),
}

sealed interface Identity {
    data class Password(val username: String, val passwordHash: String) : Identity {
        override fun toString() = "Password(username=$username)"
    }

    data class Google(val subject: String) : Identity
}

data class NewUser(val identity: Identity, val displayName: String, val role: Role)

data class User(
    val id: Long,
    val identity: Identity,
    val displayName: String,
    val role: Role,
    val failedLoginAttempts: Int = 0,
    val lockedUntil: Instant? = null,
) {
    fun isLocked(now: Instant) = lockedUntil != null && now.isBefore(lockedUntil)

    fun afterFailedLogin(now: Instant): User {
        if (isLocked(now)) return this
        val lockHasExpired = lockedUntil != null
        val attempts = if (lockHasExpired) 1 else failedLoginAttempts + 1
        return copy(
            failedLoginAttempts = attempts,
            lockedUntil = if (attempts >= MAX_FAILED_LOGINS) now.plus(LOCK_DURATION) else null,
        )
    }

    fun afterSuccessfulLogin() = copy(failedLoginAttempts = 0, lockedUntil = null)

    companion object {
        const val MAX_FAILED_LOGINS = 5
        val LOCK_DURATION: Duration = Duration.ofMinutes(15)
    }
}
