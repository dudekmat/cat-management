package com.github.dudekmat.catmanagement.user.adapter.out.persistence

import com.github.dudekmat.catmanagement.user.application.domain.model.Role
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant

@Entity
@Table(name = "app_user")
class UserEntity(
    @Id
    val id: Long,
    val username: String?,
    val passwordHash: String?,
    val googleSubject: String?,
    val displayName: String,
    @Enumerated(EnumType.STRING)
    val role: Role,
    var failedLoginAttempts: Int,
    var lockedUntil: Instant?,
)
