package com.github.dudekmat.catmanagement.user.application.port.out

import com.github.dudekmat.catmanagement.user.application.domain.model.Identity
import com.github.dudekmat.catmanagement.user.application.domain.model.NewUser
import com.github.dudekmat.catmanagement.user.application.domain.model.User

interface LoadUserPort {
    fun loadById(id: Long): User?
    fun loadByUsername(username: String): User?
    fun loadByGoogleSubject(subject: String): User?
}

interface LoadUserForLoginPort {
    fun loadAndLockByUsername(username: String): User?
}

interface CreateUserPort {
    fun createIfAbsent(user: NewUser): User?
}

interface UpdateLoginAttemptsPort {
    fun updateLoginAttempts(user: User)
}

interface PasswordHasherPort {
    fun hash(password: String): String
    fun matches(password: String, hash: String): Boolean
}
