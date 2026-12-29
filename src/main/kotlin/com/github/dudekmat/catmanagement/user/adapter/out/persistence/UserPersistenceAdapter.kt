package com.github.dudekmat.catmanagement.user.adapter.out.persistence

import com.github.dudekmat.catmanagement.user.application.domain.model.Identity
import com.github.dudekmat.catmanagement.user.application.domain.model.NewUser
import com.github.dudekmat.catmanagement.user.application.domain.model.User
import com.github.dudekmat.catmanagement.user.application.port.out.CreateUserPort
import com.github.dudekmat.catmanagement.user.application.port.out.LoadUserForLoginPort
import com.github.dudekmat.catmanagement.user.application.port.out.LoadUserPort
import com.github.dudekmat.catmanagement.user.application.port.out.UpdateLoginAttemptsPort
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Component

@Component
class UserPersistenceAdapter(
    private val repository: UserRepository,
) : LoadUserPort, LoadUserForLoginPort, CreateUserPort, UpdateLoginAttemptsPort {

    override fun loadById(id: Long) = repository.findByIdOrNull(id)?.toDomain()

    override fun loadByUsername(username: String) = repository.findByUsername(username)?.toDomain()

    override fun loadByGoogleSubject(subject: String) = repository.findByGoogleSubject(subject)?.toDomain()

    override fun loadAndLockByUsername(username: String) = repository.findAndLockByUsername(username)?.toDomain()

    override fun createIfAbsent(user: NewUser): User? {
        val password = user.identity as? Identity.Password
        val google = user.identity as? Identity.Google
        val inserted = repository.insertIfAbsent(
            password?.username, password?.passwordHash, google?.subject, user.displayName, user.role.name,
        )
        if (inserted == 0) return null
        return when (val identity = user.identity) {
            is Identity.Password -> loadByUsername(identity.username)
            is Identity.Google -> loadByGoogleSubject(identity.subject)
        }
    }

    override fun updateLoginAttempts(user: User) {
        val entity = repository.getReferenceById(user.id)
        entity.failedLoginAttempts = user.failedLoginAttempts
        entity.lockedUntil = user.lockedUntil
    }

    private fun UserEntity.toDomain() = User(
        id = id,
        identity = googleSubject?.let { Identity.Google(it) }
            ?: Identity.Password(checkNotNull(username), checkNotNull(passwordHash)),
        displayName = displayName,
        role = role,
        failedLoginAttempts = failedLoginAttempts,
        lockedUntil = lockedUntil,
    )
}
