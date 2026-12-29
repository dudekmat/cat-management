package com.github.dudekmat.catmanagement.user.application.domain.service

import com.github.dudekmat.catmanagement.common.UseCase
import com.github.dudekmat.catmanagement.common.error.ConflictException
import com.github.dudekmat.catmanagement.user.application.domain.model.Identity
import com.github.dudekmat.catmanagement.user.application.domain.model.NewUser
import com.github.dudekmat.catmanagement.user.application.domain.model.Role
import com.github.dudekmat.catmanagement.user.application.domain.model.User
import com.github.dudekmat.catmanagement.user.application.port.`in`.BootstrapAdminUseCase
import com.github.dudekmat.catmanagement.user.application.port.`in`.RegisterUserCommand
import com.github.dudekmat.catmanagement.user.application.port.`in`.RegisterUserUseCase
import com.github.dudekmat.catmanagement.user.application.port.out.CreateUserPort
import com.github.dudekmat.catmanagement.user.application.port.out.LoadUserPort
import com.github.dudekmat.catmanagement.user.application.port.out.PasswordHasherPort
import org.springframework.transaction.support.TransactionOperations

@UseCase
class RegisterUserService(
    private val createUser: CreateUserPort,
    private val loadUser: LoadUserPort,
    private val passwordHasher: PasswordHasherPort,
    private val transaction: TransactionOperations,
) : RegisterUserUseCase, BootstrapAdminUseCase {

    override fun register(command: RegisterUserCommand): User =
        create(command, Role.VIEWER) ?: throw ConflictException("username", "is already taken")

    override fun bootstrapAdmin(credentials: RegisterUserCommand) {
        val existing = loadUser.loadByUsername(credentials.username)
            ?: create(credentials, Role.ADMIN)
            ?: loadUser.loadByUsername(credentials.username)
        check(existing?.role == Role.ADMIN) {
            "Cannot create the admin: username '${credentials.username}' belongs to a user who is not an admin"
        }
    }

    private fun create(command: RegisterUserCommand, role: Role): User? {
        val identity = Identity.Password(command.username, passwordHasher.hash(command.password))
        return transaction.execute { createUser.createIfAbsent(NewUser(identity, command.username, role)) }
    }
}
